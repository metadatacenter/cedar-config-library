package org.metadatacenter.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import io.dropwizard.configuration.ConfigurationException;
import io.dropwizard.util.Duration;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

/** Immutable policy for upstream release checks. Resolving a policy performs no network or store I/O. */
public record TerminologyPolicy(
    @Valid @NotNull Refresh refresh,
    @Valid @NotNull Ingestion ingestion,
    Map<@NotBlank String, @Valid Rule> providers,
    Map<@NotBlank String, @Valid Rule> ontologyOverrides) {

  static final String RESOURCE = "cedar-terminology.yml";
  static final String PREFIX = "cedar.termPolicy";

  public TerminologyPolicy {
    providers = Map.copyOf(providers);
    ontologyOverrides = Map.copyOf(ontologyOverrides);
  }

  public record Ingestion(boolean enabled, @NotNull String classpathFile,
                          @Min(256) int heapMiB, @Min(1) int timeoutMinutes,
                          Set<@NotBlank String> stageOnly,
                          @Min(1) int maxStagingMiB, @Min(1) int minFreeMiB,
                          @Min(1) int abandonedAfterDays,
                          Map<@NotBlank String, @jakarta.validation.constraints.Pattern(regexp = "[a-f0-9]{64}") String> approvals) {
    public Ingestion {
      stageOnly = Set.copyOf(stageOnly);
      approvals = Map.copyOf(approvals);
      if (!stageOnly.isEmpty() && !stageOnly.containsAll(approvals.keySet()))
        throw new IllegalArgumentException("Approval outside stageOnly");
      if (enabled && classpathFile.isBlank()) throw new IllegalArgumentException("Ingestion requires classpathFile");
    }

    public boolean stages(String acronym) {
      return enabled && (stageOnly.isEmpty() || stageOnly.contains(acronym));
    }
  }

  public record Refresh(boolean enabled, @NotNull Duration checkEvery,
                        @Min(1) @Max(4) int maxConcurrentChecks, @NotNull Duration pollEvery) {
    public Refresh {
      requirePositive(checkEvery);
      requirePositive(pollEvery);
    }
  }

  /** Null fields inherit. A source rule cannot bypass the global off switch. */
  public record Rule(@Nullable Boolean enabled, @Nullable Duration pollEvery) {
    public Rule {
      if (pollEvery != null) requirePositive(pollEvery);
    }
  }

  public record Schedule(boolean enabled, Duration pollEvery) {}

  private static void requirePositive(Duration duration) {
    if (duration.toMilliseconds() <= 0) {
      throw new IllegalArgumentException("A refresh interval must be at least one millisecond");
    }
  }

  public Schedule scheduleFor(String provider, String acronym) {
    boolean enabled = true;
    Duration interval = refresh.pollEvery();
    for (Rule rule : new Rule[]{providers.get(provider), ontologyOverrides.get(acronym)}) {
      if (rule == null) continue;
      if (rule.enabled() != null) enabled = rule.enabled();
      if (rule.pollEvery() != null) interval = rule.pollEvery();
    }
    return new Schedule(refresh.enabled() && enabled, interval);
  }

  static TerminologyPolicy load(String policyFile, Validator validator) {
    var factory = CedarConfig.configurationFactory(TerminologyPolicy.class, validator, PREFIX);
    var packaged = new ClasspathConfigurationSourceProvider();
    String source = policyFile.isBlank() ? RESOURCE : policyFile;
    try {
      if (policyFile.isBlank()) return factory.build(packaged, RESOURCE);
      // Merge maps before binding so a single deployment setting keeps its packaged siblings.
      var yaml = YAMLMapper.builder()
          .enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
          .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).build();
      try (InputStream defaults = packaged.open(RESOURCE);
           InputStream overrides = Files.newInputStream(Path.of(policyFile))) {
        JsonNode tree = yaml.readTree(defaults);
        JsonNode overlay = yaml.readTree(overrides);
        if (!overlay.isObject()) throw new IOException("Expected a YAML mapping in " + policyFile);
        yaml.updateValue(tree, overlay);
        byte[] merged = yaml.writeValueAsBytes(tree);
        return factory.build(name -> new ByteArrayInputStream(merged), source);
      }
    } catch (IOException | ConfigurationException e) {
      throw new CedarConfigurationException(source, e);
    }
  }
}
