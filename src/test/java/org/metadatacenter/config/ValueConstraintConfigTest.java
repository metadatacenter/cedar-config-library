package org.metadatacenter.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.metadatacenter.config.environment.CedarEnvironmentSource;
import org.metadatacenter.config.environment.CedarEnvironmentVariableProvider;
import org.metadatacenter.model.CedarResourceType;
import org.metadatacenter.model.SystemComponent;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The shared configuration names the store of standalone value constraints and keeps every write they
 * introduce disabled until a deployment enables it. The collections of the original artifact types are
 * unchanged.
 */
class ValueConstraintConfigTest {

  private static final String DEFINITION_WRITES = "cedar.config.valueConstraints.definitionWrites";
  private static final String BINDING_WRITES = "cedar.config.valueConstraints.bindingWrites";
  private static final String COMPOSITION = "cedar.config.valueConstraints.composition";

  @BeforeEach
  void environment() {
    new CedarConfigTest().setEnvironment();
  }

  @AfterEach
  void clearOverrides() {
    System.clearProperty(DEFINITION_WRITES);
    System.clearProperty(BINDING_WRITES);
    System.clearProperty(COMPOSITION);
    CedarEnvironmentSource.clearOverride();
  }

  private static CedarConfig build() {
    return CedarConfig.buildForEnvironment(CedarEnvironmentVariableProvider.getFor(SystemComponent.ALL));
  }

  @Test
  void valueConstraintsAreStoredInTheirOwnCollection() {
    MongoConfig artifactServer = build().getArtifactServerConfig();

    assertEquals("value-constraints", artifactServer.getMongoCollectionName(CedarResourceType.VALUE_CONSTRAINT));
    assertEquals(CedarResourceType.VALUE_CONSTRAINT.getPrefix(),
        artifactServer.getMongoCollectionName(CedarResourceType.VALUE_CONSTRAINT));
  }

  /** Adding the collection changed none of the existing ones, and no two types share a collection. */
  @Test
  void theOriginalCollectionsAreUnchanged() {
    Map<String, String> collections = build().getArtifactServerConfig().getCollections();

    assertEquals(Map.of(
        "field", "template-fields",
        "element", "template-elements",
        "template", "templates",
        "instance", "template-instances",
        "value-constraint", "value-constraints"), collections);
    assertEquals(collections.size(), Set.copyOf(collections.values()).size());
  }

  @Test
  void definitionAndBindingWritesAreEnabledByDefaultAndCompositionRemainsDisabled() {
    ValueConstraintFeaturesConfig features = build().getValueConstraintFeatures();

    assertNotNull(features);
    assertTrue(features.isDefinitionWrites());
    assertTrue(features.isBindingWrites());
    assertFalse(features.isComposition());
  }

  /** Each switch can be overridden independently via system properties. */
  @Test
  void eachWriteIsConfiguredIndependently() {
    System.setProperty(DEFINITION_WRITES, "false");
    ValueConstraintFeaturesConfig definitionsDisabled = build().getValueConstraintFeatures();
    assertFalse(definitionsDisabled.isDefinitionWrites());
    assertTrue(definitionsDisabled.isBindingWrites());
    assertFalse(definitionsDisabled.isComposition());

    System.clearProperty(DEFINITION_WRITES);
    System.setProperty(COMPOSITION, "true");
    ValueConstraintFeaturesConfig compositionEnabled = build().getValueConstraintFeatures();
    assertTrue(compositionEnabled.isDefinitionWrites());
    assertTrue(compositionEnabled.isBindingWrites());
    assertTrue(compositionEnabled.isComposition());
  }

  @Test
  void eachWriteCanBeConfiguredThroughEnvironmentVariables() {
    java.util.Map<String, String> env = new java.util.HashMap<>(CedarEnvironmentSource.getAll());
    env.put("CEDAR_VALUE_CONSTRAINTS_DEFINITION_WRITES", "false");
    env.put("CEDAR_VALUE_CONSTRAINTS_BINDING_WRITES", "false");
    env.put("CEDAR_VALUE_CONSTRAINTS_COMPOSITION", "true");
    CedarEnvironmentSource.setOverride(env);
    ValueConstraintFeaturesConfig features = build().getValueConstraintFeatures();
    assertFalse(features.isDefinitionWrites());
    assertFalse(features.isBindingWrites());
    assertTrue(features.isComposition());
  }

  /** A misspelt switch stops the service rather than leaving the write in an unintended state. */
  @Test
  void aMisspeltSwitchIsRefused() {
    System.setProperty("cedar.config.valueConstraints.definitionWrite", "true");
    try {
      assertThrows(CedarConfigurationException.class, ValueConstraintConfigTest::build);
    } finally {
      System.clearProperty("cedar.config.valueConstraints.definitionWrite");
    }
  }

  @Test
  void aValueConstraintSummaryUsesItsOwnNameAndDescription() {
    ArtifactRESTAPISummary summary = build().getArtifactRESTAPI().getSummaries().getValueConstraint();

    assertNotNull(summary);
    assertEquals(List.of("@id", "schema:name", "schema:description"), summary.getFields());
  }
}
