package org.metadatacenter.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.metadatacenter.config.DefaultCategoryCatalog.CategorySeed;
import org.metadatacenter.config.DefaultCategoryCatalog.EveryoneRole;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DefaultCategoryCatalogTest {

  @TempDir
  Path dir;

  private DefaultCategoryCatalog load(String yaml) throws IOException {
    Path file = Files.writeString(dir.resolve("categories.yml"), yaml);
    return DefaultCategoryCatalog.load(file);
  }

  @Test
  void packagedCatalogCarriesTheSixFacetedRootsAndExpectedPermissions() {
    DefaultCategoryCatalog catalog = DefaultCategoryCatalog.loadPackaged();

    List<String> rootNames = catalog.categories().stream().map(CategorySeed::name).toList();
    assertEquals(List.of(
        "CDE",
        "Curation & Collections",
        "Domain",
        "Metadata Scope",
        "Programs & Consortia",
        "Standards & Frameworks"), rootNames);
    assertEquals(78, catalog.size());

    // Every level-1 root stays Viewer-only for Everyone so bare facet headers stay out of ordinary users' pickers.
    for (CategorySeed root : catalog.categories()) {
      assertNull(root.everyoneRole(), root.name() + " should not grant Everyone Classifier at level 1");
      assertFalse(root.description().isBlank(), root.name() + " should have a description");
    }

    // Open descriptive facets grant Everyone Classifier at level 2 and inherit it to level-3 leaves.
    Set<String> openRoots = Set.of("Domain", "Metadata Scope", "Standards & Frameworks");
    for (CategorySeed root : catalog.categories()) {
      if (openRoots.contains(root.name())) {
        assertFalse(root.children().isEmpty(), root.name() + " should have level-2 categories");
        for (CategorySeed level2 : root.children()) {
          assertEquals(EveryoneRole.CLASSIFIER, level2.everyoneRole(),
              root.name() + " / " + level2.name() + " should grant Everyone Classifier");
          for (CategorySeed level3 : level2.children()) {
            assertNull(level3.everyoneRole(),
                level3.name() + " inherits Classifier from its level-2 parent");
            assertTrue(level3.children().isEmpty(), level3.name() + " should stay within 3 levels");
          }
        }
      } else {
        for (CategorySeed child : root.children()) {
          assertNull(child.everyoneRole(), root.name() + " / " + child.name() + " should remain curated");
        }
      }
    }

    // CDE matches the identifier and metadata already wired into cedar-main.yml.
    CategorySeed cde = catalog.categories().get(0);
    assertEquals("CDE", cde.name());
    assertEquals("Common Data Element classifications", cde.description());
    assertEquals("CDE-CATEGORY-ID", cde.identifier());
    assertTrue(cde.children().isEmpty(), "NCI caDSR is seeded separately by graphDb-createCaDSRObjects");

    assertThrows(UnsupportedOperationException.class, () -> catalog.categories().clear());
  }

  @Test
  void customCatalogFileLoadsWithOptionalDescriptionAndChildren() throws IOException {
    DefaultCategoryCatalog catalog = load("""
        categories:
          - name: "Consortia"
            identifier: "CUSTOM-CONSORTIA"
            children:
              - name: "HuBMAP"
                identifier: "CUSTOM-HUBMAP"
                everyoneRole: "viewer"
        """);

    assertEquals(2, catalog.size());
    CategorySeed consortia = catalog.categories().get(0);
    assertEquals("", consortia.description());
    assertNull(consortia.everyoneRole());
    CategorySeed hubmap = consortia.children().get(0);
    assertEquals(EveryoneRole.VIEWER, hubmap.everyoneRole());
    assertTrue(hubmap.children().isEmpty());
  }

  @Test
  void invalidOrMissingCatalogsFailNamingTheSource() {
    Path missing = dir.resolve("missing.yml");
    CedarConfigurationException missingError = assertThrows(CedarConfigurationException.class,
        () -> DefaultCategoryCatalog.load(missing));
    assertTrue(missingError.getMessage().contains(missing.toString()));

    for (String yaml : new String[]{
        "",
        "categories: []",
        "categories:\n  - null",
        "categories:\n  - name: ' '\n    identifier: 'ID-1'",
        "categories:\n  - name: 'Domain'\n    identifier: ' '",
        "categories:\n  - name: 'Domain'\n    identifier: 'ID-1'\n    attachable: false",
        "categories:\n  - name: 'Domain'\n    identifier: 'ID-1'\n    everyoneRole: 'editor'",
        "categories:\n  - name: 'Domain'\n    identifier: 'ID-1'\n    everyoneRole: 'manager'",
        "categories:\n  - name: 'Domain'\n    identifier: 'DUP'\n  - name: 'Scope'\n    identifier: 'DUP'",
        "categories:\n  - name: 'Domain'\n    identifier: 'ID-1'\n    children:\n      - name: 'Bio'\n        identifier: 'ID-1'",
        "categories:\n  - name: 'Domain'\n    identifier: 'ID-1'\n  - name: 'domain'\n    identifier: 'ID-2'",
        "categories:\n  - name: 'Domain'\n    identifier: 'ID-1'\n    children:\n      - name: 'Bio'\n        identifier: 'ID-2'\n      - name: 'bio'\n        identifier: 'ID-3'",
        "categories:\n  - name: 'Domain'\n    identifier: 'ID-1'\n---\ncategories: []"
    }) {
      CedarConfigurationException error = assertThrows(CedarConfigurationException.class, () -> load(yaml), yaml);
      assertTrue(error.getMessage().contains("categories.yml"), yaml + " -> " + error.getMessage());
    }

    CedarConfigurationException emptyStreamError = assertThrows(CedarConfigurationException.class,
        () -> DefaultCategoryCatalog.load(new ByteArrayInputStream("".getBytes(StandardCharsets.UTF_8)), "inline.yml"));
    assertTrue(emptyStreamError.getMessage().contains("inline.yml"));
  }
}
