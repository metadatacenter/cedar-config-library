package org.metadatacenter.config;

public class BlueprintUIPreferences {

  private BlueprintFolderView folderView;

  private String stylesheet;

  private String preferredDateFormat;

  @SuppressWarnings("NullAway.Init")
  public BlueprintUIPreferences() {
  }

  public BlueprintFolderView getFolderView() {
    return folderView;
  }

  public String getStylesheet() {
    return stylesheet;
  }

  public String getPreferredDateFormat() {
    return preferredDateFormat;
  }

}
