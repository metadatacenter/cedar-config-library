package org.metadatacenter.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class BioPortal extends ServerConfig {

  private String apiKey;
  private String basePath;
  private int connectTimeout;
  private int socketTimeout;

  @Min(100) @Max(600_000)
  private int searchTimeout;

  @SuppressWarnings("NullAway.Init")
  public BioPortal() {
  }

  public String getApiKey() {
    return apiKey;
  }

  public String getBasePath() {
    return basePath;
  }

  public int getConnectTimeout() {
    return connectTimeout;
  }

  public int getSocketTimeout() {
    return socketTimeout;
  }

  /**
   * How many milliseconds one integrated search or retrieval may take, over all the BioPortal calls it makes.
   *
   * <p>The other two timeouts apply to each call, and both routes make their calls in series.
   */
  public int getSearchTimeout() {
    return searchTimeout;
  }
}
