package org.metadatacenter.config;

import io.dropwizard.configuration.ConfigurationException;
import io.dropwizard.configuration.ConfigurationSourceProvider;
import io.dropwizard.configuration.SubstitutingSourceProvider;
import io.dropwizard.configuration.UndefinedEnvironmentVariableException;
import io.dropwizard.configuration.YamlConfigurationFactory;
import jakarta.validation.Validation;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.metadatacenter.config.environment.CedarEnvironmentSource;
import org.metadatacenter.config.environment.CedarEnvironmentVariable;
import org.metadatacenter.config.environment.CedarEnvironmentVariableProvider;
import org.metadatacenter.model.ServerName;
import org.metadatacenter.model.SystemComponent;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class CedarConfigTest {

  private static final Pattern BARE_PLACEHOLDER = Pattern.compile("^\\s*\\w+:\\s*\\$\\{(\\w+)");

  public static final String CEDAR_ADMIN_USER_PASSWORD = "Password123";
  public static final String CEDAR_ADMIN_USER_API_KEY = "abcd-efgh";
  public static final String CEDAR_CADSR_ADMIN_USER_API_KEY = "ijkl-mnop";

  @BeforeEach
  public void setEnvironment() {
    Map<String, String> env = new HashMap<>();
    env.put(CedarEnvironmentVariable.CEDAR_VERSION.getName(), "1.0.0");
    env.put(CedarEnvironmentVariable.CEDAR_VERSION_MODIFIER.getName(), "");

    env.put(CedarEnvironmentVariable.CEDAR_HOME.getName(), "/home/cedar");
    env.put(CedarEnvironmentVariable.CEDAR_KEYCLOAK_HOME.getName(), "/home/cedar/keycloak");
    env.put(CedarEnvironmentVariable.CEDAR_KEYCLOAK_ALLOW_INSECURE_TLS.getName(), "false");

    env.put(CedarEnvironmentVariable.CEDAR_NET_GATEWAY.getName(), "127.0.0.1");

    env.put(CedarEnvironmentVariable.CEDAR_FRONTEND_BEHAVIOR.getName(), "server");
    env.put(CedarEnvironmentVariable.CEDAR_FRONTEND_TARGET.getName(), "local");
    env.put(CedarEnvironmentVariable.CEDAR_HOST.getName(), "metadatacenter.orgx");

    env.put(CedarEnvironmentVariable.CEDAR_BIOPORTAL_API_KEY.getName(), "apiKey-abcd");

    env.put(CedarEnvironmentVariable.CEDAR_GA4_TRACKING_ID.getName(), "false");

    env.put(CedarEnvironmentVariable.CEDAR_ADMIN_USER_PASSWORD.getName(), CEDAR_ADMIN_USER_PASSWORD);
    env.put(CedarEnvironmentVariable.CEDAR_ARTIFACT_SERVICE_API_KEY.getName(), "test-only-artifact-service-key-not-for-prod");
    env.put(CedarEnvironmentVariable.CEDAR_ADMIN_USER_API_KEY.getName(), CEDAR_ADMIN_USER_API_KEY);

    env.put(CedarEnvironmentVariable.CEDAR_CADSR_ADMIN_USER_API_KEY.getName(), CEDAR_CADSR_ADMIN_USER_API_KEY);

    env.put(CedarEnvironmentVariable.CEDAR_NEO4J_USER_NAME.getName(), "neo4j");
    env.put(CedarEnvironmentVariable.CEDAR_NEO4J_USER_PASSWORD.getName(), "userPassword");
    env.put(CedarEnvironmentVariable.CEDAR_NEO4J_HOST.getName(), "127.0.0.1");
    env.put(CedarEnvironmentVariable.CEDAR_NEO4J_BOLT_PORT.getName(), "7687");

    env.put(CedarEnvironmentVariable.CEDAR_MONGO_APP_USER_NAME.getName(), "cedarUser");
    env.put(CedarEnvironmentVariable.CEDAR_MONGO_APP_USER_PASSWORD.getName(), "cedarPassword");
    env.put(CedarEnvironmentVariable.CEDAR_MONGO_HOST.getName(), "localhost");
    env.put(CedarEnvironmentVariable.CEDAR_MONGO_PORT.getName(), "27017");

    env.put(CedarEnvironmentVariable.CEDAR_MESSAGING_MYSQL_HOST.getName(), "127.0.0.1");
    env.put(CedarEnvironmentVariable.CEDAR_MESSAGING_MYSQL_PORT.getName(), "3306");
    env.put(CedarEnvironmentVariable.CEDAR_MESSAGING_MYSQL_DB.getName(), "cedar_messaging");
    env.put(CedarEnvironmentVariable.CEDAR_MESSAGING_MYSQL_USER.getName(), "cedar_messaging_user");
    env.put(CedarEnvironmentVariable.CEDAR_MESSAGING_MYSQL_PASSWORD.getName(), "cedar_messaging_password");

    env.put(CedarEnvironmentVariable.CEDAR_LOG_MYSQL_HOST.getName(), "127.0.0.1");
    env.put(CedarEnvironmentVariable.CEDAR_LOG_MYSQL_PORT.getName(), "3306");
    env.put(CedarEnvironmentVariable.CEDAR_LOG_MYSQL_DB.getName(), "cedar_log");
    env.put(CedarEnvironmentVariable.CEDAR_LOG_MYSQL_USER.getName(), "cedar_log_user");
    env.put(CedarEnvironmentVariable.CEDAR_LOG_MYSQL_PASSWORD.getName(), "cedar_log_password");

    env.put(CedarEnvironmentVariable.CEDAR_DATACITE_REPOSITORY_ID.getName(), "dataCiteRepositoryId");
    env.put(CedarEnvironmentVariable.CEDAR_DATACITE_REPOSITORY_PASSWORD.getName(), "dataCiteRepositoryPassword");
    env.put(CedarEnvironmentVariable.CEDAR_DATACITE_REPOSITORY_PREFIX.getName(), "10.5072");
    env.put(CedarEnvironmentVariable.CEDAR_DATACITE_API_ENDPOINT_URL.getName(), "https://api.test.datacite.org/dois");
    env.put(CedarEnvironmentVariable.CEDAR_DATACITE_TEMPLATE_ID.getName(), "http://datacite-template-id");


    env.put(CedarEnvironmentVariable.CEDAR_TRUSTED_FOLDERS.getName(),
        "{\\\"caDSR\\\":[\\\"https://repo.metadatacenter.orgx/folders/c3a7b03c-87bb-49c4-b311-2eb1bd398c4e\\\"]}");

    env.put(CedarEnvironmentVariable.CEDAR_ROR_API_PREFIX.getName(), "https://api.ror.org/v2/");

    env.put(CedarEnvironmentVariable.CEDAR_ORCID_TOKEN_PREFIX.getName(), "https://api.sandbox.orcid.org/v3.0/");
    env.put(CedarEnvironmentVariable.CEDAR_ORCID_API_PREFIX.getName(), "https://api.sandbox.orcid.org/v3.0/");
    env.put(CedarEnvironmentVariable.CEDAR_ORCID_API_CLIENT_ID.getName(), "changeme");
    env.put(CedarEnvironmentVariable.CEDAR_ORCID_API_CLIENT_SECRET.getName(), "changeme");

    env.put(CedarEnvironmentVariable.CEDAR_COMP_TOX_API_PREFIX.getName(), "https://api-ccte.epa.gov/");
    env.put(CedarEnvironmentVariable.CEDAR_COMP_TOX_API_KEY.getName(), "changeme");

    env.put(CedarEnvironmentVariable.CEDAR_RRID_API_KEY.getName(), "changeme");

    env.put(CedarEnvironmentVariable.CEDAR_PUBMED_API_KEY.getName(), "changeme");

    env.put(CedarEnvironmentVariable.CEDAR_BIOPORTAL_REST_BASE.getName(), "http://data.bioontology.org/");

    env.put(CedarEnvironmentVariable.CEDAR_OPENSEARCH_HOST.getName(), "127.0.0.1");
    env.put(CedarEnvironmentVariable.CEDAR_OPENSEARCH_REST_PORT.getName(), "9200");

    env.put(CedarEnvironmentVariable.CEDAR_REDIS_PERSISTENT_HOST.getName(), "127.0.0.1");
    env.put(CedarEnvironmentVariable.CEDAR_REDIS_PERSISTENT_PORT.getName(), "6379");

    env.put(CedarEnvironmentVariable.CEDAR_GROUP_HTTP_PORT.getName(), "9009");
    env.put(CedarEnvironmentVariable.CEDAR_GROUP_ADMIN_PORT.getName(), "9109");
    env.put(CedarEnvironmentVariable.CEDAR_GROUP_SERVER_HOST.getName(), "127.0.0.1");

    env.put(CedarEnvironmentVariable.CEDAR_MESSAGING_HTTP_PORT.getName(), "9012");
    env.put(CedarEnvironmentVariable.CEDAR_MESSAGING_ADMIN_PORT.getName(), "9112");
    env.put(CedarEnvironmentVariable.CEDAR_MESSAGING_SERVER_HOST.getName(), "127.0.0.1");

    env.put(CedarEnvironmentVariable.CEDAR_REPO_HTTP_PORT.getName(), "9002");
    env.put(CedarEnvironmentVariable.CEDAR_REPO_ADMIN_PORT.getName(), "9102");
    env.put(CedarEnvironmentVariable.CEDAR_REPO_SERVER_HOST.getName(), "127.0.0.1");

    env.put(CedarEnvironmentVariable.CEDAR_RESOURCE_HTTP_PORT.getName(), "9007");
    env.put(CedarEnvironmentVariable.CEDAR_RESOURCE_ADMIN_PORT.getName(), "9107");
    env.put(CedarEnvironmentVariable.CEDAR_RESOURCE_SERVER_HOST.getName(), "127.0.0.1");

    env.put(CedarEnvironmentVariable.CEDAR_ARTIFACT_HTTP_PORT.getName(), "9001");
    env.put(CedarEnvironmentVariable.CEDAR_ARTIFACT_ADMIN_PORT.getName(), "9101");
    env.put(CedarEnvironmentVariable.CEDAR_ARTIFACT_SERVER_HOST.getName(), "127.0.0.1");

    env.put(CedarEnvironmentVariable.CEDAR_TERMINOLOGY_HTTP_PORT.getName(), "9004");
    env.put(CedarEnvironmentVariable.CEDAR_TERMINOLOGY_ADMIN_PORT.getName(), "9104");
    env.put(CedarEnvironmentVariable.CEDAR_TERMINOLOGY_SERVER_HOST.getName(), "127.0.0.1");

    env.put(CedarEnvironmentVariable.CEDAR_USER_HTTP_PORT.getName(), "9005");
    env.put(CedarEnvironmentVariable.CEDAR_USER_ADMIN_PORT.getName(), "9105");
    env.put(CedarEnvironmentVariable.CEDAR_USER_SERVER_HOST.getName(), "127.0.0.1");

    env.put(CedarEnvironmentVariable.CEDAR_WORKER_HTTP_PORT.getName(), "9011");
    env.put(CedarEnvironmentVariable.CEDAR_WORKER_ADMIN_PORT.getName(), "9111");
    env.put(CedarEnvironmentVariable.CEDAR_WORKER_SERVER_HOST.getName(), "127.0.0.1");

    env.put(CedarEnvironmentVariable.CEDAR_OPENVIEW_HTTP_PORT.getName(), "9013");
    env.put(CedarEnvironmentVariable.CEDAR_OPENVIEW_ADMIN_PORT.getName(), "9113");
    env.put(CedarEnvironmentVariable.CEDAR_OPENVIEW_SERVER_HOST.getName(), "127.0.0.1");

    env.put(CedarEnvironmentVariable.CEDAR_MONITOR_HTTP_PORT.getName(), "9014");
    env.put(CedarEnvironmentVariable.CEDAR_MONITOR_ADMIN_PORT.getName(), "9114");
    env.put(CedarEnvironmentVariable.CEDAR_MONITOR_SERVER_HOST.getName(), "127.0.0.1");


    env.put(CedarEnvironmentVariable.CEDAR_BRIDGE_HTTP_PORT.getName(), "9015");
    env.put(CedarEnvironmentVariable.CEDAR_BRIDGE_ADMIN_PORT.getName(), "9115");
    env.put(CedarEnvironmentVariable.CEDAR_BRIDGE_SERVER_HOST.getName(), "127.0.0.1");

    env.put(CedarEnvironmentVariable.CEDAR_TEST_USER1_ID.getName(), "https://metadatacenter.org/users/user1-uuid");
    env.put(CedarEnvironmentVariable.CEDAR_TEST_USER2_ID.getName(), "https://metadatacenter.org/users/user2-uuid");

    // The override replaces the process environment for every CEDAR read, so the configuration
    // depends on these values alone and never on the shell that runs the test.
    CedarEnvironmentSource.setOverride(env);
  }

  @AfterEach
  public void clearEnvironmentOverride() {
    CedarEnvironmentSource.clearOverride();
  }

  private CedarConfig getCedarConfig() {
    return CedarConfig.getInstance(CedarEnvironmentVariableProvider.getFor(SystemComponent.ALL));
  }

  @Test
  public void outboundHttpClassesCarryTheirDefaultsAndAcceptOverrides() {
    Map<String, String> env = new HashMap<>(CedarEnvironmentSource.getAll());
    env.keySet().removeIf(k -> k.startsWith("CEDAR_HTTP_"));
    CedarEnvironmentSource.setOverride(env);
    OutboundHttpConfig http = getCedarConfig().getOutboundHttp();

    assertEquals(1000, http.getInteractive().getConnectMillis());
    assertEquals(20000, http.getInteractive().getResponseMillis());
    assertEquals(120000, http.getBatch().getResponseMillis());

    // The one value this work changes: a second is a loopback's connect timeout, not a
    // transatlantic TLS handshake's.
    assertEquals(5000, http.getExternal().getConnectMillis());
    assertEquals(20000, http.getExternal().getResponseMillis());
    assertNotEquals(http.getInteractive().getMaxConnectionsTotal(),
        http.getExternal().getMaxConnectionsTotal());

    env.put("CEDAR_HTTP_EXTERNAL_CONNECT_MS", "8000");
    CedarEnvironmentSource.setOverride(env);
    assertEquals(8000, getCedarConfig().getOutboundHttp().getExternal().getConnectMillis());

    env.put("CEDAR_HTTP_EXTERNAL_CONNECT_MS", "10");
    CedarEnvironmentSource.setOverride(env);
    assertThrows(CedarConfigurationException.class, this::getCedarConfig);
  }

  @Test
  public void anIntegratedSearchHasALimitThatCanBeChangedButNotRemoved() {
    Map<String, String> env = new HashMap<>(CedarEnvironmentSource.getAll());
    env.keySet().removeIf(k -> k.startsWith("CEDAR_HTTP_"));
    CedarEnvironmentSource.setOverride(env);
    assertEquals(25000, getCedarConfig().getTerminologyConfig().getBioPortal().getSearchTimeout());

    env.put("CEDAR_HTTP_INTEGRATED_SEARCH_MS", "15000");
    CedarEnvironmentSource.setOverride(env);
    assertEquals(15000, getCedarConfig().getTerminologyConfig().getBioPortal().getSearchTimeout());

    env.put("CEDAR_HTTP_INTEGRATED_SEARCH_MS", "0");
    CedarEnvironmentSource.setOverride(env);
    assertThrows(CedarConfigurationException.class, this::getCedarConfig);
  }

  /** YAML reads a bare 025000 as octal, which is 10752. A quoted placeholder is read as a decimal number. */
  @Test
  public void aNumberWithALeadingZeroIsReadAsDecimal() {
    Map<String, String> env = new HashMap<>(CedarEnvironmentSource.getAll());
    env.put("CEDAR_HTTP_INTEGRATED_SEARCH_MS", "025000");
    env.put("CEDAR_RATE_LIMIT_READS_BURST", "010");
    env.put("CEDAR_RESOURCE_HTTP_PORT", "07007");
    CedarEnvironmentSource.setOverride(env);
    CedarConfig config = getCedarConfig();

    assertEquals(25000, config.getTerminologyConfig().getBioPortal().getSearchTimeout());
    assertEquals(10, config.getRateLimits().getReads().getBurst());
    assertEquals(7007, config.getServers().getResource().getHttpPort());
  }

  @Test
  public void everyNumberTheEnvironmentSuppliesIsQuoted() throws Exception {
    Set<String> numeric = Arrays.stream(CedarEnvironmentVariable.values())
        .filter(CedarEnvironmentVariable::isNumeric).map(CedarEnvironmentVariable::getName)
        .collect(Collectors.toSet());
    try (var in = new ClasspathConfigurationSourceProvider().open("cedar-main.yml")) {
      List<String> bare = new String(in.readAllBytes(), StandardCharsets.UTF_8).lines()
          .filter(line -> {
            Matcher placeholder = BARE_PLACEHOLDER.matcher(line);
            return placeholder.find() && numeric.contains(placeholder.group(1));
          }).toList();
      assertEquals(List.of(), bare, "YAML would read a leading zero in these as octal");
    }
  }

  @Test
  public void aHopAndAnAuthorityCarryTheirOwnTimeoutOverride() {
    Map<String, String> env = new HashMap<>(CedarEnvironmentSource.getAll());
    env.keySet().removeIf(k -> k.startsWith("CEDAR_HTTP_"));
    CedarEnvironmentSource.setOverride(env);
    assertEquals(15000,
        getCedarConfig().getServers().getArtifact().getTimeouts().getResponseMillis().orElseThrow());

    env.put("CEDAR_HTTP_ARTIFACT_RESPONSE_MS", "45000");
    env.put("CEDAR_HTTP_AUTHORITIES_RESPONSE_MS", "9000");
    CedarEnvironmentSource.setOverride(env);
    CedarConfig config = getCedarConfig();

    assertEquals(45000, config.getServers().getArtifact().getTimeouts().getResponseMillis().orElseThrow());
    assertEquals(9000, config.getExternalAuthorities().getTimeouts().getResponseMillis().orElseThrow());
    // A hop states a response timeout and nothing else, so its connect timeout stays its class's.
    assertTrue(config.getServers().getArtifact().getTimeouts().getConnectMillis().isEmpty());
    // A hop that states nothing overrides nothing.
    assertTrue(config.getServers().getResource().getTimeouts().isEmpty());
  }

  @Test
  public void rateLimitDefaultsAndEnvironmentOverridesAreValidated() {
    Map<String, String> env = new HashMap<>(CedarEnvironmentSource.getAll());
    env.keySet().removeIf(k -> k.startsWith("CEDAR_RATE_LIMIT_"));
    CedarEnvironmentSource.setOverride(env);
    assertEquals("observe", getCedarConfig().getRateLimits().getMode());
    assertEquals(600, getCedarConfig().getRateLimits().getReads().getRequestsPerMinute());
    env.put("CEDAR_RATE_LIMIT_MODE", "enforce");
    env.put("CEDAR_RATE_LIMIT_READS_PER_MINUTE", "42");
    CedarEnvironmentSource.setOverride(env);
    assertEquals("enforce", getCedarConfig().getRateLimits().getMode());
    assertEquals(42, getCedarConfig().getRateLimits().getReads().getRequestsPerMinute());
    env.put("CEDAR_RATE_LIMIT_READS_BURST", "0");
    CedarEnvironmentSource.setOverride(env);
    assertThrows(CedarConfigurationException.class, this::getCedarConfig);
    env.put("CEDAR_RATE_LIMIT_READS_BURST", "4");
    env.put("CEDAR_RATE_LIMIT_MODE", "enfroce");
    CedarEnvironmentSource.setOverride(env);
    assertThrows(CedarConfigurationException.class, this::getCedarConfig);
  }

  @Test
  public void theAnonymousAllowanceHasItsOwnMode() {
    Map<String, String> env = new HashMap<>(CedarEnvironmentSource.getAll());
    env.keySet().removeIf(k -> k.startsWith("CEDAR_RATE_LIMIT_"));
    env.put("CEDAR_RATE_LIMIT_MODE", "enforce");
    CedarEnvironmentSource.setOverride(env);
    RateLimitConfig.AnonymousPolicy anonymous = getCedarConfig().getRateLimits().getAnonymous();
    assertEquals("observe", anonymous.getMode(), "enforcing the user quotas must not refuse anonymous callers");
    assertEquals(900, anonymous.getRequestsPerMinute());
    assertEquals(15, anonymous.getBurst());
    assertEquals("open", anonymous.getFailureMode());
    env.put("CEDAR_RATE_LIMIT_MODE", "observe");
    env.put("CEDAR_RATE_LIMIT_ANONYMOUS_MODE", "enforce");
    env.put("CEDAR_RATE_LIMIT_ANONYMOUS_PER_MINUTE", "42");
    CedarEnvironmentSource.setOverride(env);
    assertEquals("observe", getCedarConfig().getRateLimits().getMode());
    assertEquals("enforce", getCedarConfig().getRateLimits().getAnonymous().getMode());
    assertEquals(42, getCedarConfig().getRateLimits().getAnonymous().getRequestsPerMinute());
    env.put("CEDAR_RATE_LIMIT_ANONYMOUS_MODE", "enfroce");
    CedarEnvironmentSource.setOverride(env);
    assertThrows(CedarConfigurationException.class, this::getCedarConfig);
  }

  @Test
  public void rateLimitSettingsReachEverySharedConfigurationEnvironment() {
    for (SystemComponent component : SystemComponent.values()) {
      for (CedarEnvironmentVariable variable : CedarEnvironmentVariable.values()) {
        if (variable.getName().startsWith("CEDAR_RATE_LIMIT_")) {
          assertTrue(org.metadatacenter.config.environment.CedarConfigEnvironmentDescriptor
              .getVariableNamesFor(component).contains(variable), component + ": " + variable);
        }
      }
    }
  }

  @Test
  public void testGetInstance() throws Exception {
    CedarConfig instance = getCedarConfig();
assertNotNull(instance);
  }

  @Test
  public void testKeycloakTlsVerificationIsEnabledByDefault() {
    CedarConfig instance = getCedarConfig();

    assertFalse(instance.getKeycloakConfig().isAllowInsecureTls());
  }

  @Test
  public void testKeycloakInsecureTlsRequiresExplicitOptIn() {
    Map<String, String> environment = new HashMap<>(CedarEnvironmentSource.getAll());
    environment.put(CedarEnvironmentVariable.CEDAR_KEYCLOAK_ALLOW_INSECURE_TLS.getName(), "true");
    CedarEnvironmentSource.setOverride(environment);

    CedarConfig instance = getCedarConfig();

    assertTrue(instance.getKeycloakConfig().isAllowInsecureTls());
  }

  @Test
  public void bothRelationalSchemasOnlyValidateUnlessASchemaActionIsSet() {
    String key = "hibernate.hbm2ddl.auto";
    CedarConfig unset = getCedarConfig();
    assertEquals("validate", unset.getMessagingServerConfig().getProperties().get(key));
    assertEquals("validate", unset.getDBLoggingConfig().getProperties().get(key));

    Map<String, String> environment = new HashMap<>(CedarEnvironmentSource.getAll());
    environment.put(CedarEnvironmentVariable.CEDAR_MYSQL_SCHEMA_ACTION.getName(), "update");
    CedarEnvironmentSource.setOverride(environment);
    CedarConfig development = getCedarConfig();
    assertEquals("update", development.getMessagingServerConfig().getProperties().get(key));
    assertEquals("update", development.getDBLoggingConfig().getProperties().get(key));
  }

  @Test
  public void theSchemaActionReachesEveryServiceThatOpensARelationalSchema() {
    for (SystemComponent component : new SystemComponent[]{SystemComponent.SERVER_MESSAGING,
        SystemComponent.SERVER_MONITOR, SystemComponent.SERVER_WORKER}) {
      assertTrue(org.metadatacenter.config.environment.CedarConfigEnvironmentDescriptor
          .getVariableNamesFor(component).contains(CedarEnvironmentVariable.CEDAR_MYSQL_SCHEMA_ACTION),
          component.name());
    }
  }

  @Test
  public void mysqlConnectionsShipWithVerifiedTlsPublicKeyRetrievalOffAndProfileControlledTimezone() throws Exception {
    try (var in = new ClasspathConfigurationSourceProvider().open("cedar-main.yml")) {
      String rawYaml = new String(in.readAllBytes(), StandardCharsets.UTF_8);
      assertFalse(rawYaml.contains("useSSL"), "cedar-main.yml must not hardcode useSSL");
      assertFalse(rawYaml.contains("allowPublicKeyRetrieval: \"true\""),
          "cedar-main.yml must not hardcode allowPublicKeyRetrieval=true");
      assertFalse(rawYaml.contains("serverTimezone: \"America/Los_Angeles\""),
          "cedar-main.yml must not hardcode serverTimezone=America/Los_Angeles");
      assertFalse(rawYaml.contains("aggregator is self-consistent"),
          "cedar-main.yml must not carry the stale aggregator timezone comment");
    }

    CedarConfig defaults = getCedarConfig();
    for (HibernateConfig db : new HibernateConfig[]{
        defaults.getMessagingServerConfig(), defaults.getDBLoggingConfig()}) {
      Map<String, String> props = db.getProperties();
      assertEquals("VERIFY_CA", props.get("sslMode"));
      assertEquals("false", props.get("allowPublicKeyRetrieval"));
      assertEquals("UTC", props.get("serverTimezone"));
      assertEquals("", props.get("trustCertificateKeyStoreUrl"));
      assertEquals("", props.get("trustCertificateKeyStorePassword"));
      assertEquals("", props.get("trustCertificateKeyStoreType"));
      assertFalse(props.containsKey("useSSL"));
    }

    Map<String, String> env = new HashMap<>(CedarEnvironmentSource.getAll());
    env.put(CedarEnvironmentVariable.CEDAR_MYSQL_SSL_MODE.getName(), "VERIFY_IDENTITY");
    env.put(CedarEnvironmentVariable.CEDAR_MYSQL_ALLOW_PUBLIC_KEY_RETRIEVAL.getName(), "true");
    env.put(CedarEnvironmentVariable.CEDAR_MYSQL_SERVER_TIMEZONE.getName(), "America/Los_Angeles");
    env.put(CedarEnvironmentVariable.CEDAR_MYSQL_TRUSTSTORE_URL.getName(), "file:///etc/cedar/mysql-truststore.p12");
    env.put(CedarEnvironmentVariable.CEDAR_MYSQL_TRUSTSTORE_PASSWORD.getName(), "truststore-secret");
    env.put(CedarEnvironmentVariable.CEDAR_MYSQL_TRUSTSTORE_TYPE.getName(), "PKCS12");
    CedarEnvironmentSource.setOverride(env);

    CedarConfig overridden = getCedarConfig();
    for (HibernateConfig db : new HibernateConfig[]{
        overridden.getMessagingServerConfig(), overridden.getDBLoggingConfig()}) {
      Map<String, String> props = db.getProperties();
      assertEquals("VERIFY_IDENTITY", props.get("sslMode"));
      assertEquals("true", props.get("allowPublicKeyRetrieval"));
      assertEquals("America/Los_Angeles", props.get("serverTimezone"));
      assertEquals("file:///etc/cedar/mysql-truststore.p12", props.get("trustCertificateKeyStoreUrl"));
      assertEquals("truststore-secret", props.get("trustCertificateKeyStorePassword"));
      assertEquals("PKCS12", props.get("trustCertificateKeyStoreType"));
    }
  }

  @Test
  public void mysqlPolicyAndLogLevelVariablesReachTheirDeclaredServices() {
    for (SystemComponent component : new SystemComponent[]{SystemComponent.SERVER_MESSAGING,
        SystemComponent.SERVER_MONITOR, SystemComponent.SERVER_WORKER}) {
      var declared = org.metadatacenter.config.environment.CedarConfigEnvironmentDescriptor
          .getVariableNamesFor(component);
      assertTrue(declared.contains(CedarEnvironmentVariable.CEDAR_MYSQL_SSL_MODE), component.name());
      assertTrue(declared.contains(CedarEnvironmentVariable.CEDAR_MYSQL_ALLOW_PUBLIC_KEY_RETRIEVAL), component.name());
      assertTrue(declared.contains(CedarEnvironmentVariable.CEDAR_MYSQL_SERVER_TIMEZONE), component.name());
      assertTrue(declared.contains(CedarEnvironmentVariable.CEDAR_MYSQL_TRUSTSTORE_URL), component.name());
      assertTrue(declared.contains(CedarEnvironmentVariable.CEDAR_MYSQL_TRUSTSTORE_PASSWORD), component.name());
      assertTrue(declared.contains(CedarEnvironmentVariable.CEDAR_MYSQL_TRUSTSTORE_TYPE), component.name());
    }
    assertTrue(CedarEnvironmentVariable.CEDAR_MYSQL_TRUSTSTORE_PASSWORD.isSecure());

    for (SystemComponent component : SystemComponent.values()) {
      if (component.getServerName() != null) {
        assertTrue(org.metadatacenter.config.environment.CedarConfigEnvironmentDescriptor
            .getVariableNamesFor(component).contains(CedarEnvironmentVariable.CEDAR_LOG_LEVEL), component.name());
      }
    }
  }

  @Test
  public void testOpenSearchClientResourceBoundsAreExplicit() {
    OpensearchConfig opensearch = getCedarConfig().getElasticsearchConfig();

    assertEquals(30, opensearch.getMaxConnections());
    assertEquals(30, opensearch.getMaxConnectionsPerRoute());
    assertEquals(1000, opensearch.getConnectionRequestTimeoutMillis());
    assertEquals(1000, opensearch.getConnectTimeoutMillis());
    assertEquals(30000, opensearch.getSocketTimeoutMillis());
  }

  @Test
  public void testGetInstanceIsCachedForTheSameEnvironment() throws Exception {
    CedarConfig first = getCedarConfig();
    CedarConfig second = getCedarConfig();
assertSame(first, second);
  }

  @Test
  public void testGetInstanceRebuildsForAChangedEnvironment() throws Exception {
    CedarConfig before = getCedarConfig();

    Map<String, String> merged = new HashMap<>(CedarEnvironmentSource.getAll());
    merged.put(CedarEnvironmentVariable.CEDAR_HOST.getName(), "changed.metadatacenter.orgx");
    CedarEnvironmentSource.setOverride(merged);

    CedarConfig after = getCedarConfig();
assertNotSame(before, after);
assertEquals("changed.metadatacenter.orgx", after.getHost());
  }

  /**
   * A variable the component declares but the environment does not supply reaches the sandbox as a null
   * entry. Building from it must fail and name the variable: the relaxed substitution would otherwise
   * leave the literal placeholder in place, and the service would boot with it as the password.
   */
  @Test
  public void aDeclaredVariableWithoutAValueRefusesTheConfiguration() {
    String name = CedarEnvironmentVariable.CEDAR_MONGO_APP_USER_PASSWORD.getName();
    Map<String, String> environment = new HashMap<>(CedarEnvironmentSource.getAll());
    environment.remove(name);
    CedarEnvironmentSource.setOverride(environment);

    Map<String, String> sandbox = CedarEnvironmentVariableProvider.getFor(SystemComponent.ALL);
    assertTrue(sandbox.containsKey(name) && sandbox.get(name) == null, "the sandbox carries the variable as null");

    UndefinedEnvironmentVariableException thrown =
        assertThrows(UndefinedEnvironmentVariableException.class, () -> CedarConfig.buildForEnvironment(sandbox));
    assertTrue(thrown.getMessage().contains("[" + name + "]"), thrown.getMessage());
  }

  @Test
  public void theEscapedTrustedFoldersValueMapsEachFolderToItsEntity() {
    Map<String, String> folders = getCedarConfig().getTrustedFolders().getFoldersMap();

    assertEquals(Map.of("https://repo.metadatacenter.orgx/folders/c3a7b03c-87bb-49c4-b311-2eb1bd398c4e", "caDSR"),
        folders);
  }

  @Test
  public void anUnparsableTrustedFoldersValueTrustsNoFolder() {
    Map<String, String> environment = new HashMap<>(CedarEnvironmentSource.getAll());
    environment.put(CedarEnvironmentVariable.CEDAR_TRUSTED_FOLDERS.getName(), "{\\\"caDSR\\\":");
    CedarEnvironmentSource.setOverride(environment);

    CedarConfig config = CedarConfig.buildForEnvironment(CedarEnvironmentVariableProvider.getFor(SystemComponent.ALL));

    assertEquals(Map.of(), config.getTrustedFolders().getFoldersMap());
  }

  /**
   * A value that breaks the configuration file used to end the JVM: the load logged one line and
   * called {@code System.exit}, so a test could only die alongside it. The quotes below are the case
   * that provokes it, and the reason the shell profile and the CI workflows escape them. The variable
   * substitutes into a double-quoted YAML scalar, so a bare quote closes the scalar early and leaves
   * the rest of the line as a stray token.
   */
  @Test
  public void testAValueThatBreaksTheConfigurationFileThrows() {
    Map<String, String> environment = new HashMap<>(CedarEnvironmentSource.getAll());
    environment.put(CedarEnvironmentVariable.CEDAR_TRUSTED_FOLDERS.getName(), "{\"caDSR\":[]}");
    CedarEnvironmentSource.setOverride(environment);

    Map<String, String> sandbox = CedarEnvironmentVariableProvider.getFor(SystemComponent.ALL);

    CedarConfigurationException thrown =
        assertThrows(CedarConfigurationException.class, () -> CedarConfig.buildForEnvironment(sandbox));
    assertTrue(thrown.getMessage().contains("cedar-main.yml"),
        "the failure should name the file that could not be read, but said: " + thrown.getMessage());
    assertNotNull(thrown.getCause(), "the parser's own account of the failure should be attached");
  }

  @Test
  public void testBuildForEnvironmentDoesNotCache() throws Exception {
    Map<String, String> environment = CedarEnvironmentVariableProvider.getFor(SystemComponent.ALL);
    CedarConfig first = CedarConfig.buildForEnvironment(environment);
    CedarConfig second = CedarConfig.buildForEnvironment(environment);
assertNotNull(first);
assertNotSame(first, second);
assertNotNull(first.getLinkedDataUtil());
assertNotNull(first.getMicroserviceUrlUtil());
  }

  @Test
  public void testKeycloakConfig() throws Exception {
    CedarConfig instance = getCedarConfig();
    KeycloakConfig keycloakConfig = instance.getKeycloakConfig();
assertNotNull(keycloakConfig);
assertEquals("admin-cli", keycloakConfig.getClientId());

    AdminUserConfig adminUser = instance.getAdminUserConfig();
assertNotNull(adminUser);
assertEquals("cedar-admin", adminUser.getUserName());
assertEquals(CEDAR_ADMIN_USER_PASSWORD, adminUser.getPassword());
assertEquals(CEDAR_ADMIN_USER_API_KEY, adminUser.getApiKey());
  }

  @Test
  public void testMongoConfig() throws Exception {
    CedarConfig instance = getCedarConfig();
    MongoConfig artifactServerConfig = instance.getArtifactServerConfig();
assertNotNull(artifactServerConfig);
assertEquals("cedar", artifactServerConfig.getDatabaseName());
    MongoConnection artifactMongo = artifactServerConfig.getMongoConnection();
    assertEquals(30000, artifactMongo.getServerSelectionTimeoutMillis());
    assertEquals(10000, artifactMongo.getConnectTimeoutMillis());
    assertEquals(60000, artifactMongo.getReadTimeoutMillis());
    assertEquals(120000, artifactMongo.getPoolWaitTimeoutMillis());
    assertEquals(100, artifactMongo.getMaxPoolSize());

    Map<String, String> artifactServerCollections = artifactServerConfig.getCollections();
assertNotNull(artifactServerCollections);
assertEquals("template-fields", artifactServerCollections.get("field"));
assertEquals("template-elements", artifactServerCollections.get("element"));
assertEquals("templates", artifactServerCollections.get("template"));
assertEquals("template-instances", artifactServerCollections.get("instance"));
  }

  @Test
  public void testEveryOffsetPagedApiDefaultsTo100AndAllowsAtMost500() {
    CedarConfig config = getCedarConfig();
    PaginationConfig[] paginations = {
        config.getResourceRESTAPI().getPagination(),
        config.getArtifactRESTAPI().getPagination(),
        config.getCategoryRESTAPI().getPagination()
    };
    for (PaginationConfig pagination : paginations) {
      assertEquals(100, pagination.getDefaultPageSize());
      assertEquals(500, pagination.getMaxPageSize());
    }
  }

  @Test
  public void testMySqlPoolBudgetsAreExplicitPerService() {
    HibernateConfig messaging = getCedarConfig().getMessagingServerConfig();
    HibernateConfig logging = getCedarConfig().getDBLoggingConfig();

    for (HibernateConfig config : new HibernateConfig[]{messaging, logging}) {
      assertEquals(2, config.getMinSize());
      assertEquals(2, config.getInitialSize());
      assertEquals(20, config.getMaxSize());
      assertEquals(30000, config.getMaxWaitForConnectionMillis());
      assertEquals("/* Health Check */ SELECT 1", config.getValidationQuery());
      assertTrue(config.isCheckConnectionWhileIdle());
      assertTrue(config.isCheckConnectionOnConnect());
      assertEquals(30000, config.getValidationIntervalMillis());
    }
  }

  @Test
  public void testNeo4jBoltPoolSizeIsConfigurable() throws Exception {
    CedarConfig instance = getCedarConfig();

    // The value stated in cedar-main.yml is the driver's own default, so declaring it changes
    // nothing; what it changes is that a deployment can now lower it. Before the setting existed
    // the pool ceiling was the driver's to choose and no configuration could reach it.
    assertEquals(Integer.valueOf(100), instance.getNeo4jConfig().getBolt().getMaxConnectionPoolSize());
  }

  @Test
  public void testTerminologyServerBase() throws Exception {
    CedarConfig instance = getCedarConfig();

    assertEquals("http://127.0.0.1:9004/", instance.getServers().getTerminology().getBase());
  }

  @Test
  public void testBridgeServerGetter() throws Exception {
    CedarConfig instance = getCedarConfig();

    assertSame(instance.getServers().get(ServerName.BRIDGE), instance.getServers().getBridge());
    assertEquals(9015, instance.getServers().getBridge().getHttpPort());
    // The host comes from the environment the build runs in — 127.0.0.1 under the native profile, a
    // container address under the Docker one — so asserting it made this suite pass only in native
    // mode. The port is what this configuration decides.
    assertEquals(9115, instance.getServers().getBridge().getAdminPort());
  }

  /**
   * The Monitor reads every other server's health over its application base URL, because the admin
   * connector is bound to loopback and answers no other host. Every server in {@link ServerName}
   * must therefore declare an application base URL so the Monitor can reach it under Compose as
   * well as natively.
   */
  @Test
  public void testEveryServerDeclaresAnApplicationBase() throws Exception {
    CedarConfig instance = getCedarConfig();

    for (ServerName serverName : ServerName.values()) {
      ServerConfig serverConfig = instance.getServers().get(serverName);
      assertNotNull(serverConfig, serverName + " has no server configuration");
      assertNotNull(serverConfig.getBase(),
          serverName + " has no application base URL, so its health cannot be read");
      assertTrue(serverConfig.getBase().endsWith(":" + serverConfig.getHttpPort() + "/"),
          serverName + " addresses " + serverConfig.getBase() + " rather than its application port");
    }
  }

  @Test
  public void testOpensearchConfigBindsToTheKeysCedarMainYmlStates() throws Exception {
    CedarConfig instance = getCedarConfig();
    OpensearchConfig opensearchConfig = instance.getElasticsearchConfig();

    // These bind by name alone, so a key renamed on one side only leaves Jackson with the int
    // default and no error: a keep alive of 0 expires every search context between round trips.
    assertEquals(1000, opensearchConfig.getSize());
    assertEquals(60000, opensearchConfig.getSearchContextKeepAlive());
  }

  @Test
  public void testElasticSearchSearchConfig() throws Exception {
    CedarConfig instance = getCedarConfig();
    OpensearchSettingsMappingsConfig searchSettingsMappingsConfig = instance
        .getSearchSettingsMappingsConfig();
assertNotNull(searchSettingsMappingsConfig);
assertNotNull(searchSettingsMappingsConfig.getSettings());
assertNotNull(searchSettingsMappingsConfig.getMappings());
assertNotNull(searchSettingsMappingsConfig.getMappings().getDoc());

    Map<String, Object> settings = searchSettingsMappingsConfig.getSettings();
    Map<String, Object> index = (Map<String, Object>) settings.get("index");
    Map<String, Object> mapping = (Map<String, Object>) index.get("mapping");
    assertEquals("1000", ((Map<String, Object>) mapping.get("total_fields")).get("limit"));
    Map<String, Object> analysis = (Map<String, Object>) index.get("analysis");
    assertNotNull(((Map<String, Object>) analysis.get("normalizer")).get("cedar_search_normalizer"));
  }

  /**
   * Lucene refuses a term longer than 32,766 bytes, and with it the whole document. An artifact with a longer
   * description could then never be found. Every keyword that holds text a user writes skips a longer value
   * instead: 8,191 characters fit whatever their encoding. The text itself stays searchable in summaryText.
   */
  @Test
  public void noTextAUserWritesCanKeepADocumentOutOfTheIndex() throws Exception {
    Map<String, Object> properties = (Map<String, Object>) getCedarConfig()
        .getSearchSettingsMappingsConfig().getMappings().getDoc().get("properties");
    for (String path : List.of("info/schema:name", "info/schema:description", "infoFields/fieldValueUri",
        "possibleValues/valueLabels", "possibleValues/valueSynonyms", "possibleValues/valueCodes",
        "possibleValues/valueConcepts")) {
      String[] steps = path.split("/");
      Map<String, Object> inner = (Map<String, Object>) ((Map<String, Object>) properties.get(steps[0])).get("properties");
      Map<String, Object> field = (Map<String, Object>) inner.get(steps[1]);
      if ("text".equals(field.get("type"))) {
        field = (Map<String, Object>) ((Map<String, Object>) field.get("fields")).get("keyword");
      }
      assertEquals("keyword", field.get("type"), path);
      assertEquals(8191, field.get("ignore_above"), path);
    }
    Map<String, Object> possibleValues = (Map<String, Object>) ((Map<String, Object>) properties.get("possibleValues"))
        .get("properties");
    Map<String, Object> normalizedConcepts = (Map<String, Object>) ((Map<String, Object>) ((Map<String, Object>)
        possibleValues.get("valueConcepts")).get("fields")).get("normalized");
    assertEquals("keyword", normalizedConcepts.get("type"));
    assertEquals("cedar_search_normalizer", normalizedConcepts.get("normalizer"));
    assertEquals(8191, normalizedConcepts.get("ignore_above"));
    Map<String, Object> valueCount = (Map<String, Object>) possibleValues.get("valueCount");
    assertEquals("integer", valueCount.get("type"));
  }

  /**
   * A person who types "etude" expects to find "Étude", and expects the names beginning with É among those beginning
   * with E. Every text a search reads, and the name a list sorts by, therefore drops case and accents.
   */
  @Test
  public void everySearchedTextAndTheSortedNameIgnoreCaseAndAccents() throws Exception {
    OpensearchSettingsMappingsConfig config = getCedarConfig().getSearchSettingsMappingsConfig();
    Map<String, Object> analysis = (Map<String, Object>) ((Map<String, Object>) config.getSettings().get("index")).get("analysis");
    for (String kind : List.of("analyzer", "normalizer")) {
      Map<String, Object> definition = (Map<String, Object>) ((Map<String, Object>) analysis.get(kind))
          .get(kind.equals("analyzer") ? "cedar_search_text" : "cedar_search_normalizer");
      assertEquals(List.of("lowercase", "asciifolding"), definition.get("filter"), kind);
      assertEquals(List.of("cedar_accent_marks"), definition.get("char_filter"), kind);
    }
    Map<String, Object> properties = (Map<String, Object>) config.getMappings().getDoc().get("properties");
    List<String> otherwise = new ArrayList<>();
    collectTextFields("", properties, otherwise);
    assertEquals(List.of(), otherwise);
    Map<String, Object> name = (Map<String, Object>) ((Map<String, Object>) ((Map<String, Object>) properties.get("info"))
        .get("properties")).get("schema:name");
    Map<String, Object> sort = (Map<String, Object>) ((Map<String, Object>) name.get("fields")).get("sort");
    assertEquals("cedar_search_normalizer", sort.get("normalizer"));
  }

  /** The indexed text fields that the shared analyzer does not read. */
  private static void collectTextFields(String path, Map<String, Object> fields, List<String> otherwise) {
    fields.forEach((name, value) -> {
      Map<String, Object> field = (Map<String, Object>) value;
      if ("text".equals(field.get("type")) && !Boolean.FALSE.equals(field.get("index"))
          && !"cedar_search_text".equals(field.get("analyzer"))) {
        otherwise.add(path + name);
      }
      for (String inner : List.of("properties", "fields")) {
        if (field.get(inner) instanceof Map<?, ?> nested) {
          collectTextFields(path + name + ".", (Map<String, Object>) nested, otherwise);
        }
      }
    });
  }

  /**
   * Search reads the summary only through summaryText.raw. Analyzing the parent property as well
   * multiplied the cost of writing a field with a long description many times over, for terms no
   * query read, so the parent is kept in the source and left out of the index.
   */
  @Test
  public void summaryTextIsSearchedOnlyThroughItsRawSubfield() throws Exception {
    Map<String, Object> properties = (Map<String, Object>) getCedarConfig()
        .getSearchSettingsMappingsConfig().getMappings().getDoc().get("properties");
    Map<String, Object> summary = (Map<String, Object>) properties.get("summaryText");
    assertEquals(Boolean.FALSE, summary.get("index"));
    Map<String, Object> raw = (Map<String, Object>) ((Map<String, Object>) summary.get("fields")).get("raw");
    assertEquals("text", raw.get("type"));
    assertEquals("cedar_search_text", raw.get("analyzer"));
  }

  /**
   * Dropwizard's default mapper ignores a key that binds to no property, so a misspelt or retired key
   * in cedar-main.yml would load without complaint and configure nothing. The runtime factory refuses
   * such a key, which holds every key of the shipped files to a property of the configuration classes.
   */
  @Test
  public void everyKeyOfTheMainConfigurationBindsToAProperty() throws Exception {
    assertNotNull(runtimeFactory(CedarConfig.class).build(substitutingSource(), "cedar-main.yml"));
  }

  @Test
  public void everyKeyOfTheSearchConfigurationBindsToAProperty() throws Exception {
    assertNotNull(searchFactory().build(substitutingSource(), "cedar-search.json"));
  }

  @Test
  public void theRuntimeReadingRefusesAKeyThatBindsToNoProperty() {
    ConfigurationSourceProvider misspelt = path -> new ByteArrayInputStream(
        "host: \"metadatacenter.orgx\"\nhots: \"metadatacenter.orgx\"\n".getBytes(StandardCharsets.UTF_8));

    ConfigurationException refusal = assertThrows(ConfigurationException.class,
        () -> runtimeFactory(CedarConfig.class).build(misspelt, "misspelt.yml"));
    assertTrue(refusal.getMessage().contains("hots"), refusal.getMessage());
  }

  /**
   * The services read cedar.terminology.* and cedar.test.* properties directly. Under the old override
   * prefix, cedar, Dropwizard applied them to the configuration as well, which is why the runtime read
   * had to stay lenient. They now fall outside the override prefix and leave the configuration alone.
   */
  @Test
  public void aPropertyTheServicesReadDirectlyIsNotAnOverride() throws Exception {
    String property = "cedar.terminology.openSnapshots.max";
    String previous = System.setProperty(property, "4");
    try {
      assertNotNull(runtimeFactory(CedarConfig.class).build(substitutingSource(), "cedar-main.yml"));
    } finally {
      restore(property, previous);
    }
  }

  @Test
  public void anOverrideSetsTheEntryAtItsPath() throws Exception {
    String property = CedarConfig.MAIN_OVERRIDE_PREFIX + ".host";
    String previous = System.setProperty(property, "override.orgx");
    try {
      assertEquals("override.orgx",
          runtimeFactory(CedarConfig.class).build(substitutingSource(), "cedar-main.yml").getHost());
    } finally {
      restore(property, previous);
    }
  }

  /**
   * An override of cedar-main.yml must not reach cedar-search.json, where every entry of the main file
   * is unknown. A shared prefix once let a valid override of host stop the service.
   */
  @Test
  public void anOverrideOfTheMainConfigurationLeavesTheSearchConfigurationAlone() {
    String property = CedarConfig.MAIN_OVERRIDE_PREFIX + ".host";
    String previous = System.setProperty(property, "override.orgx");
    try {
      CedarConfig config = CedarConfig.buildForEnvironment(
          CedarEnvironmentVariableProvider.getFor(SystemComponent.ALL));
      assertEquals("override.orgx", config.getHost());
      assertNotNull(config.getSearchSettingsMappingsConfig().getMappings());
    } finally {
      restore(property, previous);
    }
  }

  @Test
  public void anOverrideOfAnEntryThatBindsToNoPropertyStopsTheRead() {
    String property = CedarConfig.MAIN_OVERRIDE_PREFIX + ".hots";
    String previous = System.setProperty(property, "override.orgx");
    try {
      ConfigurationException refusal = assertThrows(ConfigurationException.class,
          () -> runtimeFactory(CedarConfig.class).build(substitutingSource(), "cedar-main.yml"));
      assertTrue(refusal.getMessage().contains("hots"), refusal.getMessage());
    } finally {
      restore(property, previous);
    }
  }

  @Test
  void deploymentPolicyAndJvmOverridesDoNotAffectStoreRoutingOrSearch(@TempDir Path dir) throws Exception {
    Path overlay = Files.writeString(dir.resolve("policy.yml"), """
        refresh:
          enabled: true
          maxConcurrentChecks: 2
        providers:
          bioportal:
            enabled: false
        ontologyOverrides:
          NCIT:
            enabled: true
            pollEvery: 12h
        """);
    String file = "cedar.config.terminology.policyFile";
    String checks = "cedar.termPolicy.refresh.maxConcurrentChecks";
    String oldFile = System.setProperty(file, overlay.toString());
    String oldChecks = System.setProperty(checks, "1");
    try {
      CedarConfig config = CedarConfig.buildForEnvironment(
          CedarEnvironmentVariableProvider.getFor(SystemComponent.ALL));
      TerminologyPolicy policy = config.getTerminologyPolicy();
      assertEquals(1, policy.refresh().maxConcurrentChecks());
      assertEquals(5, policy.refresh().checkEvery().toMinutes());
      assertFalse(policy.scheduleFor("bioportal", "HP").enabled());
      assertEquals(24, policy.scheduleFor("bioportal", "HP").pollEvery().toHours());
      assertTrue(policy.scheduleFor("bioportal", "NCIT").enabled());
      assertEquals(12, policy.scheduleFor("bioportal", "NCIT").pollEvery().toHours());
      assertEquals(30, policy.scheduleFor("getty", "AAT").pollEvery().toDays());
      assertNotNull(config.getSearchSettingsMappingsConfig().getMappings());
      assertEquals("", config.getTerminologyConfig().getLocalStore().getCatalogPath());
    } finally {
      restore(checks, oldChecks);
      restore(file, oldFile);
    }
  }

  @Test
  void defaultCategoriesLoadWithConfigAndMatchTheCdeRootDefinition() {
    CedarConfig config = getCedarConfig();
    DefaultCategoryCatalog catalog = config.getDefaultCategories();
    assertNotNull(catalog);
    GraphCategory cdeMain = config.getFolderStructureConfig().getCdeRootCategory();
    DefaultCategoryCatalog.CategorySeed cdeSeed = catalog.categories().stream()
        .filter(c -> cdeMain.getIdentifier().equals(c.identifier()))
        .findFirst()
        .orElseThrow();
    assertEquals(cdeMain.getName(), cdeSeed.name());
    assertEquals(cdeMain.getDescription(), cdeSeed.description());
  }

  private static <T> YamlConfigurationFactory<T> runtimeFactory(Class<T> type) {
    return CedarConfig.configurationFactory(type, Validation.buildDefaultValidatorFactory().getValidator(),
        CedarConfig.MAIN_OVERRIDE_PREFIX);
  }

  private static YamlConfigurationFactory<OpensearchSettingsMappingsConfig> searchFactory() {
    return CedarConfig.configurationFactory(OpensearchSettingsMappingsConfig.class,
        Validation.buildDefaultValidatorFactory().getValidator(), CedarConfig.SEARCH_OVERRIDE_PREFIX);
  }

  private static void restore(String property, String previous) {
    if (previous == null) {
      System.clearProperty(property);
    } else {
      System.setProperty(property, previous);
    }
  }

  private static SubstitutingSourceProvider substitutingSource() {
    return new SubstitutingSourceProvider(new ClasspathConfigurationSourceProvider(),
        new CedarEnvironmentVariableSubstitutor(CedarEnvironmentVariableProvider.getFor(SystemComponent.ALL)));
  }

}
