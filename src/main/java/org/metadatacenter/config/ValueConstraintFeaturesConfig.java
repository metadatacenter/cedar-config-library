package org.metadatacenter.config;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Switches for standalone value-constraint writes. Definition and binding writes are enabled by default;
 * composition remains off by default until qualified.
 *
 * <p>A value enters through {@code CEDAR_VALUE_CONSTRAINTS_*} environment variables, the shared
 * configuration file, or a {@code cedar.config.valueConstraints.*} system property.</p>
 */
public class ValueConstraintFeaturesConfig {

  /** Create, replace, publish, draft and delete standalone value constraints through the API. */
  @JsonProperty
  private boolean definitionWrites = true;

  /** Save a field, element or template that binds an exact published value-constraint revision. */
  @JsonProperty
  private boolean bindingWrites = true;

  /** Accept composite coded rules: intersections, typed reference operands and field-wide exclusions. */
  @JsonProperty
  private boolean composition = false;

  public ValueConstraintFeaturesConfig() {
  }

  public boolean isDefinitionWrites() {
    return definitionWrites;
  }

  public boolean isBindingWrites() {
    return bindingWrites;
  }

  public boolean isComposition() {
    return composition;
  }
}
