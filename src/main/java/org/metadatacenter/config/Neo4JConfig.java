package org.metadatacenter.config;

public class Neo4JConfig {

  private Neo4JBoltConfig bolt;

  @SuppressWarnings("NullAway.Init")
  public Neo4JConfig() {
  }

  public Neo4JBoltConfig getBolt() {
    return bolt;
  }
}
