package org.metadatacenter.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The fields the REST search filters on are mapped explicitly, so a fresh or empty index never infers a type for
 * them from the first document it receives. Each body-derived field sits at the top level or under
 * {@code possibleValues}, outside {@code info}, which a permission projection replaces whole.
 */
class AdvancedSearchMappingTest {

  private static JsonNode properties;

  @BeforeAll
  static void readMapping() throws Exception {
    var mapper = new ObjectMapper();
    OpensearchSettingsMappingsConfig config;
    try (var mapping = AdvancedSearchMappingTest.class.getResourceAsStream("/cedar-search.json")) {
      config = mapper.readValue(mapping, OpensearchSettingsMappingsConfig.class);
    }
    properties = mapper.valueToTree(config.getMappings().getDoc()).path("properties");
  }

  @Test
  void theVersionKeyAncestorsAndOpenStateAreTopLevelFields() {
    assertEquals("keyword", properties.at("/versionKey/type").textValue());
    assertEquals("keyword", properties.at("/ancestorFolderIds/type").textValue());
    assertEquals("boolean", properties.at("/isOpenEffective/type").textValue());
    assertEquals("keyword", properties.at("/computedEverybodyPermission/type").textValue());
    JsonNode info = properties.at("/info/properties");
    for (String field : new String[]{"versionKey", "ancestorFolderIds", "isOpenEffective"}) {
      assertFalse(info.has(field), field + " must stay outside info");
    }
  }

  @Test
  void aDescriptionIsAnExactKeywordAndAnalyzedWords() {
    JsonNode description = properties.at("/info/properties/schema:description");
    assertEquals("keyword", description.path("type").textValue());
    assertEquals(8191, description.path("ignore_above").intValue());
    assertEquals("text", description.at("/fields/raw/type").textValue());
    assertEquals("cedar_search_text", description.at("/fields/raw/analyzer").textValue());
  }

  @Test
  void anIdentifierIsANormalizedKeywordAndAnalyzedWords() {
    JsonNode identifier = properties.at("/info/properties/schema:identifier");
    assertEquals("keyword", identifier.path("type").textValue());
    assertEquals("cedar_search_normalizer", identifier.path("normalizer").textValue());
    assertEquals(8191, identifier.path("ignore_above").intValue());
    assertEquals("text", identifier.at("/fields/raw/type").textValue());
    assertEquals("cedar_search_text", identifier.at("/fields/raw/analyzer").textValue());
  }

  @Test
  void theLatestVersionFlagsAreBooleans() {
    JsonNode info = properties.at("/info/properties");
    assertEquals("boolean", info.at("/isLatestVersion/type").textValue());
    assertEquals("boolean", info.at("/isLatestPublishedVersion/type").textValue());
    assertEquals("boolean", info.at("/isLatestDraftVersion/type").textValue());
  }

  @Test
  void theSourcesKindsAndExpansionOfAnswersAreMapped() {
    JsonNode answers = properties.at("/possibleValues/properties");
    assertEquals("keyword", answers.at("/termSources/type").textValue());
    assertEquals("cedar_search_normalizer", answers.at("/termSources/normalizer").textValue());
    assertEquals("keyword", answers.at("/sourceSystems/type").textValue());
    assertEquals("cedar_search_normalizer", answers.at("/sourceSystems/normalizer").textValue());
    assertEquals("keyword", answers.at("/ruleKinds/type").textValue());
    assertTrue(answers.at("/ruleKinds/normalizer").isMissingNode(), "rule kinds are an exact vocabulary");
    assertEquals("boolean", answers.at("/answersExpanded/type").textValue());
    assertEquals("integer", answers.at("/valueCount/type").textValue());
  }
}
