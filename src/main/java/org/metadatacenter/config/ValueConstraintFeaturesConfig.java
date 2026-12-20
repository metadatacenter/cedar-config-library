package org.metadatacenter.config;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Switches for standalone value-constraint writes. All three are enabled by default, and each can be turned
 * off as an emergency kill switch. A switch that is off refuses the writes it governs with 403; reads of
 * stored value constraints never depend on any of them.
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

  /**
   * Accept composite coded rules: intersections, typed reference operands and field-wide exclusions. With it
   * off, a definition write or standalone validation that states one is refused, while flat definitions are
   * still written and every stored definition is still read.
   */
  @JsonProperty
  private boolean composition = true;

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
