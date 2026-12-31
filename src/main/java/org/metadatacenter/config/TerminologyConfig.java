package org.metadatacenter.config;

public class TerminologyConfig {

  @jakarta.validation.Valid
  private BioPortal bioPortal;
  private LocalStoreConfig localStore;
  @jakarta.validation.constraints.NotNull
  private String policyFile = "";

  public String getPolicyFile() {
    return policyFile;
  }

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
