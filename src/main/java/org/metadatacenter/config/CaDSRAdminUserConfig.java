package org.metadatacenter.config;

public class CaDSRAdminUserConfig {

  private String userName;
  private String apiKey;

  @SuppressWarnings("NullAway.Init")
  public CaDSRAdminUserConfig() {
  }

  public String getUserName() {
    return userName;
  }

  public String getApiKey() {
    return apiKey;
  }
}
