package org.metadatacenter.config;

public class UserServerConfig extends ServerConfig {

  private String usersBase;

  @SuppressWarnings("NullAway.Init")
  public UserServerConfig() {
  }

  public String getUsersBase() {
    return usersBase;
  }
}
