package org.metadatacenter.config;

public class FolderStructureConfig {

  private GraphFolder rootFolder;

  private GraphFolder usersFolder;

  private GraphGroup everybodyGroup;

  private GraphCategory rootCategory;

  private GraphCategory cdeRootCategory;

  private GraphCategory caDSRRootCategory;

  @SuppressWarnings("NullAway.Init")
  public FolderStructureConfig() {
  }

  public GraphFolder getRootFolder() {
    return rootFolder;
  }

  public GraphFolder getUsersFolder() {
    return usersFolder;
  }

  public GraphGroup getEverybodyGroup() {
    return everybodyGroup;
  }

  public GraphCategory getRootCategory() {
    return rootCategory;
  }

  public GraphCategory getCdeRootCategory() {
    return cdeRootCategory;
  }

  public GraphCategory getCaDSRRootCategory() {
    return caDSRRootCategory;
  }
}
