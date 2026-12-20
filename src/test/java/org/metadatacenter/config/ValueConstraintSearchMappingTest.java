package org.metadatacenter.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A value constraint's datatype is indexed as an exact keyword beside its other summary properties, so search can
 * return it and filter on it without reading the stored document.
 */
class ValueConstraintSearchMappingTest {

  @Test
  void theDatatypeIsAnExactKeywordOfTheSummary() throws Exception {
    var mapper = new ObjectMapper();
    var config = mapper.readValue(getClass().getResource("/cedar-search.json"), OpensearchSettingsMappingsConfig.class);
    var info = mapper.valueToTree(config.getMappings().getDoc()).path("properties").path("info").path("properties");
    assertEquals("keyword", info.at("/datatype/type").textValue());
    assertEquals("keyword", info.at("/resourceType/type").textValue());
  }
}
