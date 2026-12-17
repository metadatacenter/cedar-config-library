package org.metadatacenter.server.jsonld;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.jspecify.annotations.Nullable;
import org.metadatacenter.config.LinkedDataConfig;
import org.metadatacenter.constant.LinkedData;
import org.metadatacenter.id.CedarResourceId;
import org.metadatacenter.model.CedarResourceType;
import org.metadatacenter.model.ModelNodeNames;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

public class LinkedDataUtil {

  private static final Logger logger = LoggerFactory.getLogger(LinkedDataUtil.class);

  protected static final String SEPARATOR = "/";

  /** The namespace every CEDAR property IRI lives in. */
  private static final String PROPERTY_IRI_PREFIX = "https://schema.metadatacenter.org/properties/";

  private final LinkedDataConfig ldConfig;
  private final List<String> knownPrefixes;

  public LinkedDataUtil(LinkedDataConfig ldConfig) {
    this.ldConfig = ldConfig;
    knownPrefixes = new ArrayList<>();
    for (CedarResourceType nt : CedarResourceType.values()) {
      knownPrefixes.add(getLinkedDataPrefix(nt));
    }
  }

  private String getLinkedDataPrefix(CedarResourceType resourceType) {
    if (resourceType == CedarResourceType.USER) {
      return ldConfig.getUsersBase();
    } else {
      return ldConfig.getBase() + resourceType.getPrefix() + SEPARATOR;
    }
  }

  public String getUserId(String uuid) {
    return getLinkedDataId(CedarResourceType.USER, uuid);
  }

  public String getLinkedDataId(CedarResourceType resourceType, String uuid) {
    return getLinkedDataPrefix(resourceType) + uuid;
  }

  /** Resolve a typed HTTP selector without changing a document's stored identity. */
  public String resolveResourceId(CedarResourceType type, @Nullable String value) {
    // Groups and categories have typed HTTP paths too, but are not filesystem selectors in
    // command bodies. Keep the untyped overload's folder/artifact restriction below.
    if (type != CedarResourceType.GROUP && type != CedarResourceType.CATEGORY) {
      requireAddressableType(type);
    }
    if (value == null || value.isBlank()) {
      throw new UnresolvableIdentifierException("A resource identifier is required");
    }
    // Full IRIs retain their existing validation and lookup contract at the calling boundary.
    // In particular, do not reinterpret legacy hosts or arbitrary historical identifier paths.
    if (value.contains("://")) {
      // A local value constraint must never fall through to e.g. the field grant or metadata routes,
      // and a local IRI of another resource kind must never resolve under the value-constraint route.
      // Leave all historical identities and other deployments untouched.
      if (type != CedarResourceType.VALUE_CONSTRAINT
          && value.startsWith(getLinkedDataPrefix(CedarResourceType.VALUE_CONSTRAINT))) {
        throw new UnresolvableIdentifierException("A value constraint is not a " + type.getValue());
      }
      if (type == CedarResourceType.VALUE_CONSTRAINT) {
        for (CedarResourceType other : new CedarResourceType[]{CedarResourceType.FOLDER, CedarResourceType.FIELD,
            CedarResourceType.ELEMENT, CedarResourceType.TEMPLATE, CedarResourceType.INSTANCE}) {
          if (value.startsWith(getLinkedDataPrefix(other))) {
            throw new UnresolvableIdentifierException("A " + other.getValue() + " is not a value-constraint");
          }
        }
      }
      return value;
    }
    String typedPrefix = type.getPrefix() + "/";
    if (value.startsWith(typedPrefix)) value = value.substring(typedPrefix.length());
    if (!isShortIdentifier(value)) {
      throw new UnresolvableIdentifierException("Invalid " + type.getValue() + " identifier");
    }
    return getLinkedDataId(type, value);
  }

  /** Resolve a self-describing selector such as templates/uuid or its legacy absolute IRI. */
  public String resolveResourceId(@Nullable String value) {
    if (value == null) throw new UnresolvableIdentifierException("A resource identifier is required");
    String path = value;
    if (value.contains("://")) return value;
    int separator = path.indexOf('/');
    CedarResourceType type = separator > 0 ? CedarResourceType.forPrefix(path.substring(0, separator)) : null;
    return resolveResourceId(requireAddressableType(type), value);
  }

  /** The self-describing form used in query parameters and command bodies. */
  public String resourceRequestId(@Nullable String value) {
    String resolved = resolveResourceId(value);
    if (!resolved.startsWith(ldConfig.getBase())) return resolved;
    String relative = resolved.substring(ldConfig.getBase().length());
    int separator = relative.indexOf('/');
    if (separator <= 0 || !isShortIdentifier(relative.substring(separator + 1))) return resolved;
    CedarResourceType type = CedarResourceType.forPrefix(relative.substring(0, separator));
    return isAddressableType(type) ? relative : resolved;
  }

  /** Shorten only this deployment's canonical identities; never silently retarget another host. */
  public String resourcePathId(CedarResourceType type, String value) {
    if (isIdentifierSegment(value)) return value; // Existing repo/OpenView callers also use opaque local names.
    String resolved = resolveResourceId(type, value);
    String prefix = getLinkedDataPrefix(type);
    return resolved.startsWith(prefix) && isShortIdentifier(resolved.substring(prefix.length()))
        ? resolved.substring(prefix.length()) : resolved;
  }

  private static boolean isShortIdentifier(@Nullable String value) {
    return value != null && value.matches("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");
  }

  private static boolean isIdentifierSegment(@Nullable String value) {
    return value != null && value.matches("[A-Za-z0-9_-]+");
  }

  private static CedarResourceType requireAddressableType(@Nullable CedarResourceType type) {
    if (type == null || !isAddressableType(type)) {
      throw new UnresolvableIdentifierException("Expected a folder or artifact type");
    }
    return type;
  }

  private static boolean isAddressableType(@Nullable CedarResourceType type) {
    return type == CedarResourceType.FOLDER || type == CedarResourceType.TEMPLATE
        || type == CedarResourceType.ELEMENT || type == CedarResourceType.FIELD
        || type == CedarResourceType.INSTANCE || type == CedarResourceType.VALUE_CONSTRAINT;
  }

  public String buildNewLinkedDataId(CedarResourceType resourceType) {
    return getLinkedDataId(resourceType, UUID.randomUUID().toString());
  }

  public <T extends CedarResourceId> T buildNewLinkedDataIdObject(Class<T> type) {
    CedarResourceType cedarResourceType = CedarResourceType.forResourceIdClass(type);
    if (cedarResourceType == null) {
      throw new IllegalArgumentException("No resource type has the identifier class " + type.getName());
    }
    String id = buildNewLinkedDataId(cedarResourceType);
    CedarResourceId resourceId = CedarResourceId.build(id, cedarResourceType);
    if (resourceId == null) {
      throw new IllegalArgumentException("No identifier can be built for the resource type " + cedarResourceType);
    }
    return (T) resourceId;
  }

  public @Nullable String getUUID(@Nullable String resourceId, CedarResourceType resourceType) {
    if (resourceId != null) {
      int pos = resourceId.lastIndexOf(SEPARATOR);
      return resourceId.substring(pos + 1);
    } else {
      return null;
    }
  }

  /**
   * Adds template element instance @id's to the instance if necessary
   */
  public void addElementInstanceIds(JsonNode nodeContent, CedarResourceType resourceType) {
    if (resourceType.equals(CedarResourceType.INSTANCE)) { // this is just a check to avoid running it for other node
      // types
      Iterator<Map.Entry<String, JsonNode>> fieldsIterator = nodeContent.fields();
      while (fieldsIterator.hasNext()) {
        Map.Entry<String, JsonNode> field = fieldsIterator.next();
        if (field.getValue().isContainerNode()) {
          if (!field.getKey().equals(LinkedData.CONTEXT)) {
            addElementInstanceIdsToPotentialElementInstance(field.getValue());
          }
        }
      }
    }
  }

  private void addElementInstanceIdsToPotentialElementInstance(JsonNode fieldContent) {
    // Single value
    if (fieldContent.isObject()) {
      // Check that it is an element instance
      if (isElementInstance(fieldContent)) {
        //  and has no id
        if (needsId(fieldContent)) {
          String id = buildNewLinkedDataId(CedarResourceType.ELEMENT_INSTANCE);
          ((ObjectNode) fieldContent).put(LinkedData.ID, id);
          addElementInstanceIds(fieldContent, CedarResourceType.INSTANCE);
        }
        // iterate over possible children of element instance type
        Iterator<Map.Entry<String, JsonNode>> childrenIterator = fieldContent.fields();
        while (childrenIterator.hasNext()) {
          Map.Entry<String, JsonNode> child = childrenIterator.next();
          if (!child.getKey().equals(LinkedData.CONTEXT) && !child.getKey().equals(LinkedData.ID)) {
            addElementInstanceIdsToPotentialElementInstance(child.getValue());
          }
        }
      }
    }
    // it is an Array (Multi-instance value)
    else if (fieldContent.isArray()) {
      for (int i = 0; i < fieldContent.size(); i++) {
        addElementInstanceIdsToPotentialElementInstance(fieldContent.get(i));
      }
    }
  }

  private boolean isElementInstance(JsonNode fieldContent) {
    return fieldContent != null && fieldContent.has(LinkedData.CONTEXT);
  }

  /**
   * Assigns a property IRI to every attribute an instance names and has none for.
   *
   * <p>A user names an attribute while filling a form, so nothing could have minted an IRI for it
   * earlier: the name did not exist until then. A draft therefore carries the attribute's value at the
   * instance root and no {@code @context} term, which the model permits — an instance's context
   * requires the standard prefixes and the system keys, and no attribute name. This fills the term, so
   * that what is stored says which property the value is of.
   *
   * <p>An attribute-value field's own value is the list of attribute names it holds, so the document
   * enumerates the work rather than hiding it. The term goes in the {@code @context} of the node
   * holding the field, which is the root for a field at the top level and the occurrence's own context
   * for one inside an element.
   *
   * <p>A term already present is left alone, whoever assigned it: an identifier is worth having
   * because it is stable, and re-minting on every save would take that away. A blank name is removed
   * rather than named — an attribute with no name is draft UI state, and minting for it would create
   * a property IRI nothing can be said about.
   */
  public void addAttributeValuePropertyIris(JsonNode nodeContent, CedarResourceType resourceType) {
    if (resourceType.equals(CedarResourceType.INSTANCE)) {
      addAttributeValuePropertyIrisToNode(nodeContent);
    }
  }

  private void addAttributeValuePropertyIrisToNode(JsonNode node) {
    if (node.isArray()) {
      node.forEach(this::addAttributeValuePropertyIrisToNode);
      return;
    }
    if (!node.isObject()) {
      return;
    }
    JsonNode context = node.get(LinkedData.CONTEXT);
    if (context != null && context.isObject()) {
      nameAttributesOf(node, (ObjectNode) context);
    }
    Iterator<Map.Entry<String, JsonNode>> fieldsIterator = node.fields();
    while (fieldsIterator.hasNext()) {
      Map.Entry<String, JsonNode> field = fieldsIterator.next();
      if (!field.getKey().equals(LinkedData.CONTEXT)) {
        addAttributeValuePropertyIrisToNode(field.getValue());
      }
    }
  }

  private void nameAttributesOf(JsonNode holder, ObjectNode context) {
    Iterator<Map.Entry<String, JsonNode>> fieldsIterator = holder.fields();
    while (fieldsIterator.hasNext()) {
      Map.Entry<String, JsonNode> field = fieldsIterator.next();
      if (!isAttributeValueField(field.getValue())) {
        continue;
      }
      ArrayNode attributeNames = (ArrayNode) field.getValue();
      // Blank rows exist while an editor is waiting for a user to name an
      // attribute. They are draft UI state and cannot name a stored property.
      for (int index = attributeNames.size() - 1; index >= 0; index--) {
        if (attributeNames.get(index).asText().isBlank()) {
          attributeNames.remove(index);
        }
      }
      for (JsonNode attributeName : attributeNames) {
        String attribute = attributeName.asText();
        if (!context.has(attribute)) {
          context.put(attribute, PROPERTY_IRI_PREFIX + UUID.randomUUID());
        }
      }
    }
  }

  /** An attribute-value field is written as the list of attribute names it holds. */
  private boolean isAttributeValueField(JsonNode value) {
    if (!value.isArray() || value.isEmpty()) {
      return false;
    }
    for (JsonNode entry : value) {
      if (!entry.isTextual()) {
        return false;
      }
    }
    return true;
  }

  /**
   * Removes the {@code @context} terms of attributes nothing names any more.
   *
   * <p>The server assigns a property IRI to every attribute a user names, and leaves an assigned one
   * alone. Nothing removed one, so a context kept a definition for every attribute a user ever renamed
   * or deleted — a term for a word the document no longer uses.
   *
   * <p>Three questions decide each term, and two of them need the template, which is why this is given
   * one rather than working on the document alone:
   *
   * <ul>
   *   <li>Does the template declare a child of that name? Then it is structure. It stays whether the
   *       instance carries the child or not — an unfilled child is absent from the body and its
   *       definition still belongs there. {@code instances/005} in the shared corpus carries two.</li>
   *   <li>Does an attribute-value field name it? Then it is in use, and stays.</li>
   *   <li>Otherwise it is the orphan, and goes — but only if the IRI is one the repository assigned.
   *       An author who mapped a child to a term from a real vocabulary chose that IRI deliberately,
   *       and it is the point of the key.</li>
   * </ul>
   *
   * <p>An orphan and a structural term are indistinguishable inside the document: both are a name in
   * the context, mapped to a {@code .../properties/...} address, used nowhere in the body. Only the
   * template tells them apart, which is why the obvious rule — drop what the body does not use —
   * deletes an author's work.
   */
  public void pruneOrphanPropertyIris(JsonNode instance, JsonNode template, CedarResourceType resourceType) {
    if (resourceType.equals(CedarResourceType.INSTANCE) && instance != null && template != null) {
      pruneNode(instance, template);
    }
  }

  private void pruneNode(JsonNode instanceNode, JsonNode schemaNode) {
    if (instanceNode == null || !instanceNode.isObject() || schemaNode == null || !schemaNode.isObject()) {
      return;
    }
    Set<String> declared = declaredChildNames(schemaNode);
    ObjectNode context = contextOf(instanceNode);
    if (context != null) {
      Set<String> inUse = attributeNamesIn(instanceNode);
      List<String> orphans = new ArrayList<>();
      Iterator<Map.Entry<String, JsonNode>> terms = context.fields();
      while (terms.hasNext()) {
        Map.Entry<String, JsonNode> term = terms.next();
        JsonNode iri = term.getValue();
        boolean assignedHere = iri.isTextual() && iri.asText().startsWith(PROPERTY_IRI_PREFIX);
        if (assignedHere && !declared.contains(term.getKey()) && !inUse.contains(term.getKey())) {
          orphans.add(term.getKey());
        }
      }
      orphans.forEach(context::remove);
    }
    JsonNode schemaProperties = schemaNode.get(ModelNodeNames.JSON_SCHEMA_PROPERTIES);
    if (schemaProperties == null || !schemaProperties.isObject()) {
      return;
    }
    for (String childName : declared) {
      JsonNode childSchema = childDefinition(schemaProperties.get(childName));
      JsonNode childInstance = instanceNode.get(childName);
      if (childSchema == null || childInstance == null) {
        continue;
      }
      if (childInstance.isArray()) {
        childInstance.forEach(occurrence -> pruneNode(occurrence, childSchema));
      } else {
        pruneNode(childInstance, childSchema);
      }
    }
  }

  /** Every attribute name the attribute-value fields of this node currently hold. */
  private Set<String> attributeNamesIn(JsonNode node) {
    Set<String> names = new LinkedHashSet<>();
    Iterator<Map.Entry<String, JsonNode>> fieldsIterator = node.fields();
    while (fieldsIterator.hasNext()) {
      Map.Entry<String, JsonNode> field = fieldsIterator.next();
      if (isAttributeValueField(field.getValue())) {
        field.getValue().forEach(name -> names.add(name.asText()));
      }
    }
    return names;
  }

  private Set<String> declaredChildNames(JsonNode schemaNode) {
    return new LinkedHashSet<>(childNames(schemaNode));
  }

  private @Nullable ObjectNode contextOf(JsonNode node) {
    JsonNode context = node.get(LinkedData.CONTEXT);
    return context != null && context.isObject() ? (ObjectNode) context : null;
  }

  /** Field kinds a container gives no property IRI: they carry no value a property could name. */
  private static final Set<String> UNMAPPED_INPUT_TYPES =
      Set.of("page-break", "section-break", "richtext", "image", "youtube", "attribute-value");

  /**
   * Assigns a property IRI to every child of a template or element that has none.
   *
   * <p>A container maps each child's name to the property the child's value is of, in the `@context`
   * block of the schema it renders. The name is the author's and can change; the property IRI is the
   * identity underneath it, so it is the repository's to assign, exactly as an attribute's is. Both
   * model libraries used to derive one from the child's name — reproducible, but an identity nothing
   * assigned, and one that would change the moment the author renamed the child.
   *
   * <p>Only a child that carries a value is mapped. A static field displays something and holds
   * nothing, and an attribute-value field's names are mapped in the instance rather than here, so
   * neither takes an entry — which is what both libraries have always done.
   *
   * <p>A mapping already present is left alone, whoever wrote it: most carry an IRI the author chose
   * from a real vocabulary, and that is the point of the key.
   */
  public void addChildPropertyIris(JsonNode nodeContent, CedarResourceType resourceType) {
    if (resourceType.equals(CedarResourceType.TEMPLATE) || resourceType.equals(CedarResourceType.ELEMENT)) {
      addChildPropertyIrisToContainer(nodeContent);
    }
  }

  private void addChildPropertyIrisToContainer(JsonNode container) {
    if (!container.isObject()) {
      return;
    }
    JsonNode properties = container.get(ModelNodeNames.JSON_SCHEMA_PROPERTIES);
    if (properties == null || !properties.isObject()) {
      return;
    }
    ObjectNode contextProperties = contextPropertiesOf(properties);
    for (String childName : childNames(container)) {
      JsonNode child = childDefinition(properties.get(childName));
      if (child == null || isUnmapped(child)) {
        continue;
      }
      if (contextProperties != null) {
        if (!contextProperties.has(childName)) {
          ObjectNode mapping = contextProperties.putObject(childName);
          mapping.putArray(ModelNodeNames.JSON_SCHEMA_ENUM).add(PROPERTY_IRI_PREFIX + UUID.randomUUID());
        }
        requireChild(properties, childName);
      }
      addChildPropertyIrisToContainer(child); // an element maps its own children
    }
  }

  /**
   * The schema properties that are actual CEDAR children. `_ui.order` is a
   * presentation index over this structure, not the authority for whether a
   * property exists.
   */
  private List<String> childNames(JsonNode container) {
    List<String> names = new ArrayList<>();
    JsonNode properties = container.get(ModelNodeNames.JSON_SCHEMA_PROPERTIES);
    if (properties != null && properties.isObject()) {
      properties.fields().forEachRemaining(entry -> {
        JsonNode child = childDefinition(entry.getValue());
        JsonNode ui = child == null ? null : child.get(ModelNodeNames.UI);
        if (ui != null && ui.isObject()) {
          names.add(entry.getKey());
        }
      });
    }
    return names;
  }

  /** A multi-instance child is an array; the child itself is what the array holds. */
  private @Nullable JsonNode childDefinition(@Nullable JsonNode declared) {
    if (declared == null || !declared.isObject()) {
      return null;
    }
    JsonNode items = declared.get(ModelNodeNames.JSON_SCHEMA_ITEMS);
    return items != null && items.isObject() ? items : declared;
  }

  private boolean isUnmapped(JsonNode child) {
    return UNMAPPED_INPUT_TYPES.contains(child.path(ModelNodeNames.UI).path(ModelNodeNames.UI_FIELD_INPUT_TYPE).asText());
  }

  private @Nullable ObjectNode contextPropertiesOf(JsonNode properties) {
    JsonNode context = properties.get(LinkedData.CONTEXT);
    if (context == null || !context.isObject()) {
      return null;
    }
    JsonNode contextProperties = context.get(ModelNodeNames.JSON_SCHEMA_PROPERTIES);
    return contextProperties != null && contextProperties.isObject() ? (ObjectNode) contextProperties : null;
  }

  /** A mapped child is required of the instance's context, as the renderer writes it. */
  private void requireChild(JsonNode properties, String childName) {
    JsonNode context = properties.get(LinkedData.CONTEXT);
    if (context == null || !context.isObject()) {
      return;
    }
    JsonNode required = context.get(ModelNodeNames.JSON_SCHEMA_REQUIRED);
    if (required == null) {
      required = ((ObjectNode) context).putArray(ModelNodeNames.JSON_SCHEMA_REQUIRED);
    }
    if (required != null && required.isArray() && !containsText(required, childName)) {
      ((ArrayNode) required).add(childName);
    }
  }

  private boolean containsText(JsonNode array, String value) {
    for (JsonNode entry : array) {
      if (entry.isTextual() && value.equals(entry.asText())) {
        return true;
      }
    }
    return false;
  }

  /**
   * Whether an element occurrence is asking for an identifier.
   *
   * <p>Two spellings mean the same thing, and both have to be answered. A client that leaves the key
   * out is the older shape. A client that writes {@code "@id": null} is saying so explicitly, which is
   * what the model libraries now write for a node that has no identity yet: an occurrence exists in a
   * document before anything can name it, and null is the honest value until the server assigns one.
   * Only {@code has} was checked here, so a null-valued key counted as an identifier already present
   * and the occurrence was passed over — the null then survived into storage.
   *
   * <p>An empty string is deliberately not treated as absent. It is not an identifier and not an
   * honest absence of one, and both model libraries now refuse to read it, so quietly minting over it
   * would hide whoever writes it. Stored artifacts carrying one are patched rather than repaired in
   * passing; see the backend roadmap.
   */
  private boolean needsId(JsonNode fieldContent) {
    JsonNode id = fieldContent.get(LinkedData.ID);
    return id == null || id.isNull();
  }

  public boolean isValidId(String id) {
    String uuid = null;
    if (id != null) {
      for (String prefix : knownPrefixes) {
        if (uuid == null && id.startsWith(prefix)) {
          uuid = id.substring(prefix.length());
        }
      }
    }
    if (uuid != null) {
      return !uuid.trim().isEmpty();
    }
    return false;
  }

}
