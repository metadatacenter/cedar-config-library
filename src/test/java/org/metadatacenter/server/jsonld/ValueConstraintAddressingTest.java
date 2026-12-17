package org.metadatacenter.server.jsonld;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.metadatacenter.config.LinkedDataConfig;
import org.metadatacenter.id.CedarValueConstraintId;
import org.metadatacenter.model.CedarResourceType;
import org.metadatacenter.model.ModelNodeNames;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A standalone value constraint is minted, addressed and resolved under its own collection by the
 * configured identity builder. Its identity never reads as a field's, and no supplied identifier is
 * retargeted to another deployment.
 */
class ValueConstraintAddressingTest {

  private static final String BASE = "https://repo.metadatacenter.orgx/";
  private static final String UUID = "10000000-0000-4000-8000-000000000001";

  private LinkedDataUtil identifiers() throws Exception {
    return new LinkedDataUtil(new ObjectMapper().readValue(
        "{\"base\":\"" + BASE + "\",\"usersBase\":\"https://user.metadatacenter.orgx/users/\"}",
        LinkedDataConfig.class));
  }

  @Test
  void aNewValueConstraintIsMintedUnderItsOwnCollection() throws Exception {
    LinkedDataUtil ids = identifiers();

    CedarValueConstraintId id = ids.buildNewLinkedDataIdObject(CedarValueConstraintId.class);

    assertTrue(id.getId().matches(BASE + "value-constraints/[0-9a-f-]{36}"), id.getId());
    assertTrue(ids.buildNewLinkedDataId(CedarResourceType.VALUE_CONSTRAINT).startsWith(BASE + "value-constraints/"));
  }

  @Test
  void aValueConstraintSelectorResolvesLikeEveryOtherArtifact() throws Exception {
    LinkedDataUtil ids = identifiers();
    CedarResourceType type = CedarResourceType.VALUE_CONSTRAINT;
    String selector = "value-constraints/" + UUID;
    String iri = BASE + selector;

    assertEquals(iri, ids.resolveResourceId(selector));
    assertEquals(iri, ids.resolveResourceId(type, selector));
    assertEquals(iri, ids.resolveResourceId(type, UUID));
    assertEquals(iri, ids.resolveResourceId(type, iri));
    assertEquals(selector, ids.resourceRequestId(iri));
    assertEquals(UUID, ids.resourcePathId(type, iri));
  }

  /** The same UUID under the field collection is a field, and a selector of one type never resolves as the other. */
  @Test
  void aFieldSelectorNeverResolvesAsAValueConstraint() throws Exception {
    LinkedDataUtil ids = identifiers();

    assertEquals(BASE + "template-fields/" + UUID, ids.resolveResourceId("template-fields/" + UUID));
    assertThrows(UnresolvableIdentifierException.class,
        () -> ids.resolveResourceId(CedarResourceType.VALUE_CONSTRAINT, "template-fields/" + UUID));
    assertThrows(UnresolvableIdentifierException.class,
        () -> ids.resolveResourceId(CedarResourceType.FIELD, "value-constraints/" + UUID));
    assertThrows(UnresolvableIdentifierException.class, () -> ids.resolveResourceId("value-domains/" + UUID));
  }

  @Test
  void aLocalConstraintIriCannotReachAnotherKindsPermissions() throws Exception {
    LinkedDataUtil ids = identifiers();
    String iri = BASE + "value-constraints/" + UUID;
    for (CedarResourceType kind : java.util.List.of(CedarResourceType.FIELD, CedarResourceType.ELEMENT,
        CedarResourceType.TEMPLATE, CedarResourceType.INSTANCE, CedarResourceType.FOLDER)) {
      assertThrows(UnresolvableIdentifierException.class, () -> ids.resolveResourceId(kind, iri));
      String otherIri = BASE + kind.getPrefix() + "/" + UUID;
      assertThrows(UnresolvableIdentifierException.class,
          () -> ids.resolveResourceId(CedarResourceType.VALUE_CONSTRAINT, otherIri));
    }
  }

  /** An absolute identifier from another deployment is passed through whole, never rewritten to this one. */
  @Test
  void anotherDeploymentsValueConstraintIsNotRetargeted() throws Exception {
    LinkedDataUtil ids = identifiers();
    String foreign = "https://repo.metadatacenter.org/value-constraints/" + UUID;

    assertEquals(foreign, ids.resolveResourceId(foreign));
    assertEquals(foreign, ids.resourceRequestId(foreign));
    assertEquals(foreign, ids.resourcePathId(CedarResourceType.VALUE_CONSTRAINT, foreign));
  }

  /** The core resource type and the shared model constants agree on the JSON-LD type. */
  @Test
  void theResourceTypeAndTheModelNamesAgree() {
    assertEquals(ModelNodeNames.VALUE_CONSTRAINT_SCHEMA_ARTIFACT_TYPE_IRI,
        CedarResourceType.AtType.VALUE_CONSTRAINT);
    assertSame(CedarResourceType.VALUE_CONSTRAINT,
        CedarResourceType.forAtType(ModelNodeNames.VALUE_CONSTRAINT_SCHEMA_ARTIFACT_TYPE_IRI));
  }
}
