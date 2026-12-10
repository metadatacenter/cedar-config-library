package org.metadatacenter.config;

public class TerminologyConfig {

  private BioPortal bioPortal;
  private LocalStoreConfig localStore;

  @SuppressWarnings("NullAway.Init")
  public TerminologyConfig() {
  }

  public BioPortal getBioPortal() {
    return bioPortal;
  }

  public LocalStoreConfig getLocalStore() {
    return localStore;
  }
}
