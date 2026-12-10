package org.metadatacenter.config;

public class ExternalAuthorityORCID {
  private String tokenPrefix;

  private String apiPrefix;

  private String clientId;

  private String clientSecret;

  @SuppressWarnings("NullAway.Init")
  public ExternalAuthorityORCID() {
  }

  public String getTokenPrefix() {
    return tokenPrefix;
  }

  public String getApiPrefix() {
    return apiPrefix;
  }

  public String getClientId() {
    return clientId;
  }

  public String getClientSecret() {
    return clientSecret;
  }
}
