package org.metadatacenter.config;

import org.metadatacenter.model.ServerName;

public class ServersConfig {

  private ServerConfig group;

  private ServerConfig messaging;

  private ServerConfig repo;

  private ResourceServerConfig resource;

  private ServerConfig artifact;

  private ServerConfig terminology;

  private UserServerConfig user;

  private ServerConfig worker;

  private OpenviewServerConfig openview;

  private ServerConfig monitor;

  private ServerConfig bridge;

  @SuppressWarnings("NullAway.Init")
  public ServersConfig() {
  }

  public ServerConfig getGroup() {
    return group;
  }

  public ServerConfig getMessaging() {
    return messaging;
  }

  public ServerConfig getRepo() {
    return repo;
  }

  public ResourceServerConfig getResource() {
    return resource;
  }

  public ServerConfig getArtifact() {
    return artifact;
  }

  public ServerConfig getTerminology() {
    return terminology;
  }

  public UserServerConfig getUser() {
    return user;
  }

  public ServerConfig getWorker() {
    return worker;
  }

  public OpenviewServerConfig getOpenview() {
    return openview;
  }

  public ServerConfig getMonitor() {
    return monitor;
  }

  public ServerConfig getBridge() {
    return bridge;
  }

  public ServerConfig get(ServerName serverName) {
    switch (serverName) {
      case GROUP:
        return group;
      case MESSAGING:
        return messaging;
      case REPO:
        return repo;
      case RESOURCE:
        return resource;
      case ARTIFACT:
        return artifact;
      case TERMINOLOGY:
        return terminology;
      case USER:
        return user;
      case WORKER:
        return worker;
      case OPENVIEW:
        return openview;
      case MONITOR:
        return monitor;
      case BRIDGE:
        return bridge;
      default:
        throw new IllegalArgumentException("No configuration for server " + serverName);
    }
  }
}
