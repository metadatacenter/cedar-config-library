package org.metadatacenter.config;

public class CacheServerConnection {

  private String host;

  private int port;

  private int timeout;

  @SuppressWarnings("NullAway.Init")
  public CacheServerConnection() {
  }

  public String getHost() {
    return host;
  }

  public int getPort() {
    return port;
  }

  public int getTimeout() {
    return timeout;
  }

}
