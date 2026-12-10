package org.metadatacenter.config;

public class AbstractCacheServer {

  private CacheServerConnection connection;

  @SuppressWarnings("NullAway.Init")
  public AbstractCacheServer() {
  }

  public CacheServerConnection getConnection() {
    return connection;
  }

}
