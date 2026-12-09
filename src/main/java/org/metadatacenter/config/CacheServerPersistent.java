package org.metadatacenter.config;

import java.util.Map;
import org.jspecify.annotations.Nullable;

public class CacheServerPersistent extends AbstractCacheServer {

  private Map<String, String> queueNames;

  @SuppressWarnings("NullAway.Init")
  public CacheServerPersistent() {
  }

  public Map<String, String> getQueueNames() {
    return queueNames;
  }

  public @Nullable String getQueueName(String id) {
    return queueNames.get(id);
  }
}
