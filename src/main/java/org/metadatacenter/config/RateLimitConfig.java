package org.metadatacenter.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

/** Per-user quotas and the shared anonymous allowance. Redis holds usage, never authoritative policy. */
public class RateLimitConfig {
  @JsonProperty @NotNull @Pattern(regexp = "off|observe|enforce")
  private String mode = "observe";
  @JsonProperty @NotNull @Pattern(regexp = "[A-Za-z0-9_-]{1,64}")
  private String redisKeyPrefix = "CEDAR-RATE-LIMIT";
  @JsonProperty @Min(10) @Max(5000)
  private int redisTimeoutMillis = 100;
  @JsonProperty @Valid @NotNull private Policy total = new Policy(720, 40, "open");
  @JsonProperty @Valid @NotNull private Policy reads = new Policy(600, 30, "open");
  @JsonProperty @Valid @NotNull private Policy writes = new Policy(120, 10, "closed");
  @JsonProperty @Valid @NotNull private AnonymousPolicy anonymous = new AnonymousPolicy();

  public String getMode() { return mode; }
  public String getRedisKeyPrefix() { return redisKeyPrefix; }
  public int getRedisTimeoutMillis() { return redisTimeoutMillis; }
  public Policy getTotal() { return total; }
  public Policy getReads() { return reads; }
  public Policy getWrites() { return writes; }
  public AnonymousPolicy getAnonymous() { return anonymous; }

  public static class Policy {
    @JsonProperty @Min(1) @Max(1000000) private int requestsPerMinute;
    @JsonProperty @Min(1) @Max(1000000) private int burst;
    @JsonProperty @NotNull @Pattern(regexp = "open|closed") private String failureMode;
    public Policy() { this(600, 30, "open"); }
    public Policy(int rate, int burst, String failureMode) {
      this.requestsPerMinute = rate;
      this.burst = burst;
      this.failureMode = failureMode;
    }
    public int getRequestsPerMinute() { return requestsPerMinute; }
    public int getBurst() { return burst; }
    public String getFailureMode() { return failureMode; }
  }

  /**
   * What all callers together may spend of one credential the deployment holds, on the routes that ask for no
   * credential. Its mode is its own, so enforcing the user quotas does not start refusing anonymous callers.
   */
  public static class AnonymousPolicy extends Policy {
    @JsonProperty @NotNull @Pattern(regexp = "off|observe|enforce") private String mode = "observe";
    public AnonymousPolicy() { super(900, 15, "open"); }
    public String getMode() { return mode; }
  }
}
