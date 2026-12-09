package org.metadatacenter.config;

public class AdminUserConfig {

  private String userName;
  private String password;
  private String apiKey;

  @SuppressWarnings("NullAway.Init")
  public AdminUserConfig() {
  }

  public String getUserName() {
    return userName;
  }

  public String getPassword() {
    return password;
  }

  public String getApiKey() {
    return apiKey;
  }
}
