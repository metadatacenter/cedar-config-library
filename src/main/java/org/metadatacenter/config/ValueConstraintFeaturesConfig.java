package org.metadatacenter.config;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Switches for the writes that standalone value constraints introduce. Readers of the new type need no
 * switch: services recognize and return existing value constraints whatever these say. Each write stays
 * disabled until its milestone is qualified, and each one is enabled on its own.
 *
 * <p>A value enters through {@code CEDAR_VALUE_CONSTRAINTS_*} environment variables, the shared
 * configuration file, or a {@code cedar.config.valueConstraints.*} system property. None of these
 * switches enables a creation affordance in a browser application.</p>
 */
public class ValueConstraintFeaturesConfig {

  /** Create, replace, publish, draft and delete standalone value constraints through the API. */
  @JsonProperty
  private boolean definitionWrites = false;

  /** Save a field, element or template that binds an exact published value-constraint revision. */
  @JsonProperty
  private boolean bindingWrites = false;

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
