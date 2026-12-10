package org.metadatacenter.config;

import org.jspecify.annotations.Nullable;

public class GraphGroup {

  private String name;

  private @Nullable String displayName;

  private String description;

  @SuppressWarnings("NullAway.Init")
  public GraphGroup() {
  }

  public String getName() {
    return name;
  }

  public @Nullable String getDisplayName() {
    return displayName;
  }

  public String getDescription() {
    return description;
  }
}
