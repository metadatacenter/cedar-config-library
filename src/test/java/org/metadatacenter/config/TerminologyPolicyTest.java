package org.metadatacenter.config;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TerminologyPolicyTest {
  private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();
  @TempDir Path dir;

  private TerminologyPolicy load(String yaml) throws IOException {
    Path file = Files.writeString(dir.resolve("checks.yml"), yaml);
    return TerminologyPolicy.load(file.toString(), VALIDATOR);
  }

  @Test
  void packagedPolicyIsDormantAndUsesCatalogProviderNames() {
    TerminologyPolicy policy = TerminologyPolicy.load("", VALIDATOR);
    assertFalse(policy.refresh().enabled());
    assertFalse(policy.ingestion().enabled());
    assertEquals(3, policy.refresh().maxConcurrentChecks());
    assertEquals(1, policy.scheduleFor("github", "MEDGEN").pollEvery().toDays());
    assertEquals(7, policy.scheduleFor("obofoundry", "GO").pollEvery().toDays());
    assertEquals(7, policy.scheduleFor("ols", "CPONT").pollEvery().toDays());
    assertThrows(UnsupportedOperationException.class, () -> policy.providers().clear());
  }

  @Test
  void stagingScopeIsIndependentOfDiscoveryAndConstrainedByDiskPolicy() throws IOException {
    var policy = load("""
        refresh: {enabled: true}
        ingestion: {enabled: true, classpathFile: /opt/worker.cp, stageOnly: [HP], maxStagingMiB: 512}
        """);
    var ingest = policy.ingestion();
    assertTrue(ingest.stages("HP"));
    assertFalse(ingest.stages("hp"));
    assertFalse(ingest.stages("GO"));
    assertTrue(policy.scheduleFor("obofoundry", "GO").enabled());
    assertEquals(512, ingest.maxStagingMiB());
    assertEquals(4096, ingest.minFreeMiB());
    assertEquals(7, ingest.abandonedAfterDays());
    assertFalse(load("ingestion: {stageOnly: [HP]}").ingestion().stages("HP"));
    assertTrue(load("ingestion: {enabled: true, classpathFile: /opt/worker.cp}").ingestion().stages("GO"));
    assertThrows(UnsupportedOperationException.class, () -> ingest.stageOnly().clear());
  }

  @Test
  void globalDisableWinsEvenForAnExplicitlyEnabledOntology() throws IOException {
    var policy = load("ontologyOverrides: {NCIT: {enabled: true}}");
    var schedule = policy.scheduleFor("bioportal", "NCIT");
    assertFalse(schedule.enabled());
    assertEquals(24, schedule.pollEvery().toHours());
  }

  @Test
  void aPartialOverrideInheritsEachSettingAndDoesNotLeakAcrossBuilds() throws IOException {
    var policy = load("""
        refresh: {enabled: true}
        providers:
          ols: {enabled: false, pollEvery: 3d}
        ontologyOverrides:
          CPONT: {pollEvery: 2d}
        """);
    assertFalse(policy.scheduleFor("ols", "CPONT").enabled());
    assertEquals(2, policy.scheduleFor("ols", "CPONT").pollEvery().toDays());
    assertEquals(3, policy.scheduleFor("ols", "OTHER").pollEvery().toDays());
    assertTrue(policy.scheduleFor("url", "OTHER").enabled());
    assertFalse(TerminologyPolicy.load("", VALIDATOR).refresh().enabled());
  }

  @Test
  void missingOrInvalidOverridesFailWithTheFileName() {
    Path missing = dir.resolve("missing.yml");
    var failure = assertThrows(CedarConfigurationException.class,
        () -> TerminologyPolicy.load(missing.toString(), VALIDATOR));
    assertTrue(failure.getMessage().contains(missing.toString()));
    for (String yaml : new String[]{"", "[]", "refresh: {enabld: true}",
        "ingestion: {stageOnly: [' ']}", "ingestion: {stageOnly: [HP], approvals: {GO: '" + "a".repeat(64) + "'}}",
        "ingestion: {maxStagingMiB: 0}", "ingestion: {minFreeMiB: -1}", "ingestion: {abandonedAfterDays: 0}",
        "ingestion: {enabled: true}", "ingestion: {approvals: {GO: latest}}",
        "refresh: {enabled: true, enabled: false}", "refresh: {}\n---\nrefresh: {}",
        "refresh: {checkEvery: 0m}", "refresh: {maxConcurrentChecks: 0}",
        "refresh: {maxConcurrentChecks: 5}", "providers: {ols: {pollEvery: soon}}",
        "providers: {ols: {pollEvery: 0d}}", "ontologyOverrides: {NCIT: {polEvery: 4h}}",
        "ontologyOverrides: {' ': {enabled: true}}"}) {
      var error = assertThrows(CedarConfigurationException.class, () -> load(yaml), yaml);
      assertTrue(error.getMessage().contains("checks.yml"), yaml);
    }
  }
}
