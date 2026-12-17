package org.metadatacenter.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BooleanSearchMappingTest {
  @Test
  void answerRowsAreSeparateFromTheLegacyFields() throws Exception {
    var mapper = new ObjectMapper();
    var config = mapper.readValue(getClass().getResource("/cedar-search.json"), OpensearchSettingsMappingsConfig.class);
    var properties = mapper.valueToTree(config.getMappings().getDoc()).path("properties");
    assertEquals("keyword", properties.at("/info/properties/schema:isBasedOn/type").textValue());
    assertEquals("keyword", properties.at("/booleanTemplate/type").textValue());
    assertEquals("nested", properties.at("/booleanAnswers/type").textValue());
    assertEquals("keyword", properties.at("/booleanAnswers/properties/path/type").textValue());
    assertEquals("boolean", properties.at("/booleanAnswers/properties/values/type").textValue());
    assertEquals("nested", properties.at("/infoFields/type").textValue());
    var value = properties.at("/infoFields/properties/fieldValue");
    assertEquals("text", value.path("type").textValue());
    assertEquals("double", value.at("/fields/numeric/type").textValue());
    assertEquals("date", value.at("/fields/date/type").textValue());
  }
}
