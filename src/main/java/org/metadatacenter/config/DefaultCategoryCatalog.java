package org.metadatacenter.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Immutable catalog of pre-canned categories seeded beneath CEDAR's internal root category.
 *
 * <p>Validation enforces the same structural invariants Neo4j maintains: every category has a
 * non-blank name and unique identifier, sibling names are unique case-insensitively, and any
 * Everyone role is limited to {@link EveryoneRole#VIEWER} or {@link EveryoneRole#CLASSIFIER}.
 */
public record DefaultCategoryCatalog(List<CategorySeed> categories) {

  static final String RESOURCE = "cedar-default-categories.yml";

  private static final YAMLMapper YAML = YAMLMapper.builder()
      .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
      .enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
      .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
      .build();

  public DefaultCategoryCatalog {
    if (categories == null || categories.isEmpty()) {
      throw new IllegalArgumentException("Default category catalog must declare at least one top-level category");
    }
    categories = List.copyOf(categories);
    Set<String> seenIdentifiers = new HashSet<>();
    validateSiblings(categories, "root", seenIdentifiers);
  }

  public enum EveryoneRole {
    @JsonProperty("viewer") VIEWER,
    @JsonProperty("classifier") CLASSIFIER
  }

  public record CategorySeed(
      String name,
      String description,
      String identifier,
      @Nullable EveryoneRole everyoneRole,
      List<CategorySeed> children) {

    public CategorySeed {
      if (name == null || name.isBlank()) {
        throw new IllegalArgumentException("Category seed name must not be blank");
      }
      if (identifier == null || identifier.isBlank()) {
        throw new IllegalArgumentException("Category seed '" + name + "' must declare a non-blank identifier");
      }
      description = description == null ? "" : description;
      children = children == null ? List.of() : List.copyOf(children);
    }

    int countSubtree() {
      int total = 1;
      for (CategorySeed child : children) {
        total += child.countSubtree();
      }
      return total;
    }
  }

  /** Total number of categories across every level of this catalog. */
  public int size() {
    int total = 0;
    for (CategorySeed root : categories) {
      total += root.countSubtree();
    }
    return total;
  }

  public static DefaultCategoryCatalog loadPackaged() {
    var provider = new ClasspathConfigurationSourceProvider();
    try (InputStream in = provider.open(RESOURCE)) {
      return load(in, RESOURCE);
    } catch (IOException e) {
      throw new CedarConfigurationException(RESOURCE, e);
    }
  }

  public static DefaultCategoryCatalog load(Path file) {
    String source = file.toString();
    try (InputStream in = Files.newInputStream(file)) {
      return load(in, source);
    } catch (IOException e) {
      throw new CedarConfigurationException(source, e);
    }
  }

  static DefaultCategoryCatalog load(InputStream in, String source) {
    try {
      DefaultCategoryCatalog catalog = YAML.readValue(in, DefaultCategoryCatalog.class);
      if (catalog == null) {
        throw new IOException("Expected a YAML mapping in " + source);
      }
      return catalog;
    } catch (IOException | IllegalArgumentException e) {
      throw new CedarConfigurationException(source, e);
    }
  }

  private static void validateSiblings(List<CategorySeed> siblings, String parentLabel, Set<String> seenIdentifiers) {
    Set<String> seenNames = new HashSet<>();
    for (CategorySeed seed : siblings) {
      if (seed == null) {
        throw new IllegalArgumentException("Null category entry under " + parentLabel);
      }
      if (!seenIdentifiers.add(seed.identifier())) {
        throw new IllegalArgumentException("Duplicate category seed identifier: " + seed.identifier());
      }
      String normalizedName = seed.name().toLowerCase(Locale.ROOT);
      if (!seenNames.add(normalizedName)) {
        throw new IllegalArgumentException(
            "Duplicate sibling category name '" + seed.name() + "' under " + parentLabel);
      }
      validateSiblings(seed.children(), seed.name(), seenIdentifiers);
    }
  }
}
