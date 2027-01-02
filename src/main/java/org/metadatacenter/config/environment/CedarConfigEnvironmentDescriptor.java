package org.metadatacenter.config.environment;

import org.metadatacenter.model.SystemComponent;

import java.util.*;

public class CedarConfigEnvironmentDescriptor {

  private static final Map<CedarEnvironmentVariable, Set<SystemComponent>> variableToComponent;
  private static final Map<SystemComponent, Set<CedarEnvironmentVariable>> componentToVariable;

  static {
    List<SystemComponent> allMicroservices = new ArrayList<>();
    for (SystemComponent sc : SystemComponent.values()) {
      if (sc.getServerName() != null) {
        allMicroservices.add(sc);
      }
    }

    variableToComponent = new LinkedHashMap<>();
    for (CedarEnvironmentVariable env : CedarEnvironmentVariable.values()) {
      Set<SystemComponent> systemComponents = new LinkedHashSet<>();
      systemComponents.add(SystemComponent.ALL);
      variableToComponent.put(env, systemComponents);
    }

    Set<SystemComponent> cedarVersion = componentsOf(CedarEnvironmentVariable.CEDAR_VERSION);
    // gulpfile.js replaces in version.js
    cedarVersion.add(SystemComponent.FRONTEND_DEVELOPMENT);
    cedarVersion.add(SystemComponent.FRONTEND_TEST);
    cedarVersion.add(SystemComponent.FRONTEND_PRODUCTION);
    // Every service reports its own version on /server-report/build, which the monitoring Deploy page
    // reads to find the service that a deploy missed. The variable was declared by the frontends
    // alone, so it was set on the box and in no server's sandbox: each one reported a null version
    // while the shell two directories away could print it.
    cedarVersion.addAll(allMicroservices);

    Set<SystemComponent> cedarVersionModifier = componentsOf(CedarEnvironmentVariable.CEDAR_VERSION_MODIFIER);
    // gulpfile.js replaces in version.js
    cedarVersionModifier.add(SystemComponent.FRONTEND_DEVELOPMENT);
    cedarVersionModifier.add(SystemComponent.FRONTEND_TEST);
    cedarVersionModifier.add(SystemComponent.FRONTEND_PRODUCTION);
    // Reported beside the version for the same reason. On prod the modifier is what distinguishes two
    // payloads built from one source commit, so a deploy check that omits it can agree on the version
    // and still be comparing different things.
    cedarVersionModifier.addAll(allMicroservices);

    Set<SystemComponent> cedarHome = componentsOf(CedarEnvironmentVariable.CEDAR_HOME);
    cedarHome.add(SystemComponent.ADMIN_TOOL); // generate-nginx-config, export dir
    cedarHome.add(SystemComponent.CADSR_TOOL);
    cedarHome.add(SystemComponent.UTIL_BIN); // utility shell scripts
    // The monitoring server's /host routes read the checkout and the log directory under CEDAR_HOME.
    // Only the monitor declares it: no other service has business looking at the box's filesystem, and
    // widening the sandbox past what a component actually reads is what the sandbox exists to prevent.
    cedarHome.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> keycloakHome = componentsOf(CedarEnvironmentVariable.CEDAR_KEYCLOAK_HOME);
    keycloakHome.add(SystemComponent.UTIL_BIN); // utility shell scripts

    Set<SystemComponent> keycloakAllowInsecureTls =
        componentsOf(CedarEnvironmentVariable.CEDAR_KEYCLOAK_ALLOW_INSECURE_TLS);
    keycloakAllowInsecureTls.add(SystemComponent.ADMIN_TOOL);
    keycloakAllowInsecureTls.addAll(allMicroservices);

    Set<SystemComponent> cedarFrontendBeh = componentsOf(CedarEnvironmentVariable.CEDAR_FRONTEND_BEHAVIOR);
    // gulpfile.js decides that it should or not start a server for the front end code
    cedarFrontendBeh.add(SystemComponent.FRONTEND_DEVELOPMENT);
    cedarFrontendBeh.add(SystemComponent.FRONTEND_TEST);
    cedarFrontendBeh.add(SystemComponent.FRONTEND_PRODUCTION);

    Set<SystemComponent> cedarFrontendTarget = componentsOf(CedarEnvironmentVariable.CEDAR_FRONTEND_TARGET);
    // gulpfile.js replaces this in several files, frontend connects to this server
    cedarFrontendTarget.add(SystemComponent.FRONTEND_DEVELOPMENT);
    cedarFrontendTarget.add(SystemComponent.FRONTEND_TEST);
    cedarFrontendTarget.add(SystemComponent.FRONTEND_PRODUCTION);

    Set<SystemComponent> cedarHost = componentsOf(CedarEnvironmentVariable.CEDAR_HOST);
    cedarHost.add(SystemComponent.ADMIN_TOOL); // generate-nginx-config, all Keycloak related tasks
    cedarHost.add(SystemComponent.CADSR_TOOL);
    // gulpfile.js replaces values in url-service.conf.json and test-env.js
    cedarHost.add(SystemComponent.FRONTEND_DEVELOPMENT);
    cedarHost.add(SystemComponent.FRONTEND_TEST);
    cedarHost.add(SystemComponent.FRONTEND_PRODUCTION);
    // all the microservices
    cedarHost.addAll(allMicroservices);

    Set<SystemComponent> cedarBioportalApiKey = componentsOf(CedarEnvironmentVariable.CEDAR_BIOPORTAL_API_KEY);
    cedarBioportalApiKey.add(SystemComponent.SERVER_TERMINOLOGY);

    Set<SystemComponent> cedarBioportalRestBase = componentsOf(CedarEnvironmentVariable.CEDAR_BIOPORTAL_REST_BASE);
    cedarBioportalRestBase.add(SystemComponent.SERVER_TERMINOLOGY);

    Set<SystemComponent> cedarGA4TrackingId = componentsOf(CedarEnvironmentVariable.CEDAR_GA4_TRACKING_ID);
    // gulpfile.js replaces in version.js
    cedarGA4TrackingId.add(SystemComponent.FRONTEND_DEVELOPMENT);
    cedarGA4TrackingId.add(SystemComponent.FRONTEND_TEST);
    cedarGA4TrackingId.add(SystemComponent.FRONTEND_PRODUCTION);

    Set<SystemComponent> cedarNeo4jUserPassword = componentsOf(CedarEnvironmentVariable.CEDAR_NEO4J_USER_PASSWORD);
    cedarNeo4jUserPassword.add(SystemComponent.ADMIN_TOOL);
    cedarNeo4jUserPassword.add(SystemComponent.CADSR_TOOL);
    cedarNeo4jUserPassword.addAll(allMicroservices);

    Set<SystemComponent> cedarNeo4jUserName = componentsOf(CedarEnvironmentVariable.CEDAR_NEO4J_USER_NAME);
    cedarNeo4jUserName.addAll(cedarNeo4jUserPassword);

    Set<SystemComponent> cedarNeo4jHost = componentsOf(CedarEnvironmentVariable.CEDAR_NEO4J_HOST);
    cedarNeo4jHost.addAll(cedarNeo4jUserPassword);

    Set<SystemComponent> cedarNeo4jBoltPort = componentsOf(CedarEnvironmentVariable.CEDAR_NEO4J_BOLT_PORT);
    cedarNeo4jBoltPort.addAll(cedarNeo4jUserPassword);

    Set<SystemComponent> cedarAdminUserApiKey = componentsOf(CedarEnvironmentVariable.CEDAR_ADMIN_USER_API_KEY);
    cedarAdminUserApiKey.add(SystemComponent.ADMIN_TOOL); // all neo4j, keycloak related tasks + search reindex
    cedarAdminUserApiKey.add(SystemComponent.CADSR_TOOL);
    cedarAdminUserApiKey.add(SystemComponent.KEYCLOAK_EVENT_LISTENER); // user login callback, auth with this
    cedarAdminUserApiKey.add(SystemComponent.SERVER_RESOURCE); // index regeneration
    cedarAdminUserApiKey.add(SystemComponent.SERVER_WORKER); // SearchPermissionExecutorService
    cedarAdminUserApiKey.add(SystemComponent.SERVER_MESSAGING); // messages from processes
    cedarAdminUserApiKey.add(SystemComponent.SERVER_MONITOR);
    cedarAdminUserApiKey.add(SystemComponent.SERVER_OPENVIEW);
    cedarAdminUserApiKey.add(SystemComponent.SERVER_BRIDGE);

    Set<SystemComponent> cedarAdminUserPasswd = componentsOf(CedarEnvironmentVariable.CEDAR_ADMIN_USER_PASSWORD);
    cedarAdminUserPasswd.add(SystemComponent.ADMIN_TOOL); // all keycloak related tasks
    cedarAdminUserPasswd.add(SystemComponent.CADSR_TOOL);
    cedarAdminUserPasswd.add(SystemComponent.SERVER_MONITOR);
    cedarAdminUserPasswd.add(SystemComponent.SERVER_USER); // Needed to get external identifiers for login providers, e.g., ORCID

    Set<SystemComponent> cedarCaDSRAdminUserApiKey = componentsOf(CedarEnvironmentVariable.CEDAR_CADSR_ADMIN_USER_API_KEY);
    cedarCaDSRAdminUserApiKey.add(SystemComponent.ADMIN_TOOL);
    cedarCaDSRAdminUserApiKey.add(SystemComponent.CADSR_TOOL);

    // The artifact server keeps the artifact documents in Mongo, and the admin tool initializes, wipes and
    // exports that database. No other component opens a Mongo connection.
    Set<SystemComponent> cedarMongoUserName = componentsOf(CedarEnvironmentVariable.CEDAR_MONGO_APP_USER_NAME);
    cedarMongoUserName.add(SystemComponent.ADMIN_TOOL);
    cedarMongoUserName.add(SystemComponent.SERVER_ARTIFACT);

    Set<SystemComponent> cedarMongoUserPasswd = componentsOf(CedarEnvironmentVariable.CEDAR_MONGO_APP_USER_PASSWORD);
    cedarMongoUserPasswd.addAll(cedarMongoUserName);// used together with the username

    Set<SystemComponent> cedarMongoHost = componentsOf(CedarEnvironmentVariable.CEDAR_MONGO_HOST);
    cedarMongoHost.addAll(cedarMongoUserName);// used together with the username

    Set<SystemComponent> cedarPortMongo = componentsOf(CedarEnvironmentVariable.CEDAR_MONGO_PORT);
    cedarPortMongo.addAll(cedarMongoUserName);// used together with the username

    Set<SystemComponent> cedarOpensearchHost = componentsOf(CedarEnvironmentVariable.CEDAR_OPENSEARCH_HOST);
    cedarOpensearchHost.add(SystemComponent.SERVER_WORKER);
    cedarOpensearchHost.add(SystemComponent.SERVER_RESOURCE);
    cedarOpensearchHost.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarOpenSearchRestPort = componentsOf(CedarEnvironmentVariable.CEDAR_OPENSEARCH_REST_PORT);
    cedarOpenSearchRestPort.addAll(cedarOpensearchHost);

    // The monitor reads this datasource to report what the messaging database holds, alongside the
    // log database it already declares below. Reporting a datasource means connecting to it, and a
    // component that has not declared these sees the template's placeholders instead of a server.
    Set<SystemComponent> cedarMessagingMysqlHost = componentsOf(CedarEnvironmentVariable.CEDAR_MESSAGING_MYSQL_HOST);
    cedarMessagingMysqlHost.add(SystemComponent.SERVER_MESSAGING);
    cedarMessagingMysqlHost.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarMessagingMysqlPort = componentsOf(CedarEnvironmentVariable.CEDAR_MESSAGING_MYSQL_PORT);
    cedarMessagingMysqlPort.add(SystemComponent.SERVER_MESSAGING);
    cedarMessagingMysqlPort.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarMessagingMysqlDb = componentsOf(CedarEnvironmentVariable.CEDAR_MESSAGING_MYSQL_DB);
    cedarMessagingMysqlDb.add(SystemComponent.SERVER_MESSAGING);
    cedarMessagingMysqlDb.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarMessagingMysqlUser = componentsOf(CedarEnvironmentVariable.CEDAR_MESSAGING_MYSQL_USER);
    cedarMessagingMysqlUser.add(SystemComponent.SERVER_MESSAGING);
    cedarMessagingMysqlUser.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarMessagingMysqlPassword = componentsOf(CedarEnvironmentVariable.CEDAR_MESSAGING_MYSQL_PASSWORD);
    cedarMessagingMysqlPassword.add(SystemComponent.SERVER_MESSAGING);
    cedarMessagingMysqlPassword.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarLoggingMysqlHost = componentsOf(CedarEnvironmentVariable.CEDAR_LOG_MYSQL_HOST);
    cedarLoggingMysqlHost.add(SystemComponent.SERVER_WORKER);
    cedarLoggingMysqlHost.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarLoggingMysqlPort = componentsOf(CedarEnvironmentVariable.CEDAR_LOG_MYSQL_PORT);
    cedarLoggingMysqlPort.add(SystemComponent.SERVER_WORKER);
    cedarLoggingMysqlPort.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarLoggingMysqlDb = componentsOf(CedarEnvironmentVariable.CEDAR_LOG_MYSQL_DB);
    cedarLoggingMysqlDb.add(SystemComponent.SERVER_WORKER);
    cedarLoggingMysqlDb.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarLoggingMysqlUser = componentsOf(CedarEnvironmentVariable.CEDAR_LOG_MYSQL_USER);
    cedarLoggingMysqlUser.add(SystemComponent.SERVER_WORKER);
    cedarLoggingMysqlUser.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarLoggingMysqlPassword = componentsOf(CedarEnvironmentVariable.CEDAR_LOG_MYSQL_PASSWORD);
    cedarLoggingMysqlPassword.add(SystemComponent.SERVER_WORKER);
    cedarLoggingMysqlPassword.add(SystemComponent.SERVER_MONITOR);

    for (CedarEnvironmentVariable mysqlPolicyVariable : new CedarEnvironmentVariable[]{
        CedarEnvironmentVariable.CEDAR_MYSQL_SCHEMA_ACTION,
        CedarEnvironmentVariable.CEDAR_MYSQL_SSL_MODE,
        CedarEnvironmentVariable.CEDAR_MYSQL_ALLOW_PUBLIC_KEY_RETRIEVAL,
        CedarEnvironmentVariable.CEDAR_MYSQL_SERVER_TIMEZONE,
        CedarEnvironmentVariable.CEDAR_MYSQL_TRUSTSTORE_URL,
        CedarEnvironmentVariable.CEDAR_MYSQL_TRUSTSTORE_PASSWORD,
        CedarEnvironmentVariable.CEDAR_MYSQL_TRUSTSTORE_TYPE}) {
      Set<SystemComponent> mysqlComponents = componentsOf(mysqlPolicyVariable);
      mysqlComponents.add(SystemComponent.SERVER_MESSAGING);
      mysqlComponents.add(SystemComponent.SERVER_WORKER);
      mysqlComponents.add(SystemComponent.SERVER_MONITOR);
    }

    componentsOf(CedarEnvironmentVariable.CEDAR_LOG_LEVEL).addAll(allMicroservices);

    Set<SystemComponent> dataCiteRepositoryId = componentsOf(CedarEnvironmentVariable.CEDAR_DATACITE_REPOSITORY_ID);
    dataCiteRepositoryId.add(SystemComponent.SERVER_BRIDGE);
    Set<SystemComponent> dataCiteRepositoryPassword = componentsOf(CedarEnvironmentVariable.CEDAR_DATACITE_REPOSITORY_PASSWORD);
    dataCiteRepositoryPassword.add(SystemComponent.SERVER_BRIDGE);
    Set<SystemComponent> dataCiteRepositoryPrefix = componentsOf(CedarEnvironmentVariable.CEDAR_DATACITE_REPOSITORY_PREFIX);
    dataCiteRepositoryPrefix.add(SystemComponent.SERVER_BRIDGE);
    Set<SystemComponent> dataCiteApiEndpointUrl = componentsOf(CedarEnvironmentVariable.CEDAR_DATACITE_API_ENDPOINT_URL);
    dataCiteApiEndpointUrl.add(SystemComponent.SERVER_BRIDGE);
    Set<SystemComponent> dataCiteTemplateId = componentsOf(CedarEnvironmentVariable.CEDAR_DATACITE_TEMPLATE_ID);
    dataCiteTemplateId.add(SystemComponent.SERVER_BRIDGE);
    Set<SystemComponent> dataCiteEnabled = componentsOf(CedarEnvironmentVariable.CEDAR_DATACITE_ENABLED);
    dataCiteEnabled.add(SystemComponent.SERVER_BRIDGE);
    // cedar-template-editor's gulpfile reads this and bakes the answer into the built payload, so the
    // frontends consume it as surely as the bridge server does. The declaration was missing, which made
    // the descriptor disagree with the build about who reads the variable.
    dataCiteEnabled.add(SystemComponent.FRONTEND_DEVELOPMENT);
    dataCiteEnabled.add(SystemComponent.FRONTEND_TEST);
    dataCiteEnabled.add(SystemComponent.FRONTEND_PRODUCTION);

    Set<SystemComponent> redisPersistentHost = componentsOf(CedarEnvironmentVariable.CEDAR_REDIS_PERSISTENT_HOST);
    redisPersistentHost.addAll(allMicroservices);
    redisPersistentHost.add(SystemComponent.ADMIN_TOOL);
    redisPersistentHost.add(SystemComponent.CADSR_TOOL);

    Set<SystemComponent> redisPersistentPort = componentsOf(CedarEnvironmentVariable.CEDAR_REDIS_PERSISTENT_PORT);
    redisPersistentPort.addAll(allMicroservices);
    redisPersistentPort.add(SystemComponent.ADMIN_TOOL);
    redisPersistentPort.add(SystemComponent.CADSR_TOOL);

    Set<SystemComponent> cedarHttpPortGroup = componentsOf(CedarEnvironmentVariable.CEDAR_GROUP_HTTP_PORT);
    cedarHttpPortGroup.add(SystemComponent.SERVER_GROUP);
    cedarHttpPortGroup.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarAdminPortGroup = componentsOf(CedarEnvironmentVariable.CEDAR_GROUP_ADMIN_PORT);
    cedarAdminPortGroup.add(SystemComponent.SERVER_GROUP);
    cedarAdminPortGroup.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarServerHostGroup = componentsOf(CedarEnvironmentVariable.CEDAR_GROUP_SERVER_HOST);
    cedarServerHostGroup.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarHttpPortMessaging = componentsOf(CedarEnvironmentVariable.CEDAR_MESSAGING_HTTP_PORT);
    cedarHttpPortMessaging.add(SystemComponent.SERVER_MESSAGING);
    cedarHttpPortMessaging.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarAdminPortMessaging = componentsOf(CedarEnvironmentVariable.CEDAR_MESSAGING_ADMIN_PORT);
    cedarAdminPortMessaging.add(SystemComponent.SERVER_MESSAGING);
    cedarAdminPortMessaging.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarServerHostMessaging = componentsOf(CedarEnvironmentVariable.CEDAR_MESSAGING_SERVER_HOST);
    cedarServerHostMessaging.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarHttpPortUser = componentsOf(CedarEnvironmentVariable.CEDAR_USER_HTTP_PORT);
    cedarHttpPortUser.add(SystemComponent.SERVER_MONITOR);
    cedarHttpPortUser.addAll(allMicroservices);
    Set<SystemComponent> cedarAdminPortUser = componentsOf(CedarEnvironmentVariable.CEDAR_USER_ADMIN_PORT);
    cedarAdminPortUser.add(SystemComponent.SERVER_USER);
    cedarAdminPortUser.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarServerHostUser = componentsOf(CedarEnvironmentVariable.CEDAR_USER_SERVER_HOST);
    cedarServerHostUser.add(SystemComponent.SERVER_MESSAGING);
    cedarServerHostUser.add(SystemComponent.SERVER_OPENVIEW);
    cedarServerHostUser.add(SystemComponent.SERVER_RESOURCE);
    cedarServerHostUser.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarHttpPortRepo = componentsOf(CedarEnvironmentVariable.CEDAR_REPO_HTTP_PORT);
    cedarHttpPortRepo.add(SystemComponent.SERVER_REPO);
    cedarHttpPortRepo.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarAdminPortRepo = componentsOf(CedarEnvironmentVariable.CEDAR_REPO_ADMIN_PORT);
    cedarAdminPortRepo.add(SystemComponent.SERVER_REPO);
    cedarAdminPortRepo.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarServerHostRepo = componentsOf(CedarEnvironmentVariable.CEDAR_REPO_SERVER_HOST);
    cedarServerHostRepo.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarHttpPortResource = componentsOf(CedarEnvironmentVariable.CEDAR_RESOURCE_HTTP_PORT);
    cedarHttpPortResource.add(SystemComponent.SERVER_RESOURCE);
    cedarHttpPortResource.add(SystemComponent.SERVER_BRIDGE);
    cedarHttpPortResource.add(SystemComponent.SERVER_REPO);
    cedarHttpPortResource.add(SystemComponent.SERVER_OPENVIEW);
    cedarHttpPortResource.add(SystemComponent.ADMIN_TOOL);
    cedarHttpPortResource.add(SystemComponent.CADSR_TOOL);
    cedarHttpPortResource.add(SystemComponent.SERVER_MONITOR);
    // The Keycloak event listener posts every login and user change to the resource server, at the
    // host and port it reads from Keycloak's own environment.
    cedarHttpPortResource.add(SystemComponent.KEYCLOAK_EVENT_LISTENER);
    Set<SystemComponent> cedarAdminPortResource = componentsOf(CedarEnvironmentVariable.CEDAR_RESOURCE_ADMIN_PORT);
    cedarAdminPortResource.add(SystemComponent.SERVER_RESOURCE);
    cedarAdminPortResource.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarServerHostResource = componentsOf(CedarEnvironmentVariable.CEDAR_RESOURCE_SERVER_HOST);
    cedarServerHostResource.add(SystemComponent.SERVER_BRIDGE);
    cedarServerHostResource.add(SystemComponent.SERVER_REPO);
    cedarServerHostResource.add(SystemComponent.SERVER_OPENVIEW);
    cedarServerHostResource.add(SystemComponent.SERVER_MONITOR);
    cedarServerHostResource.add(SystemComponent.KEYCLOAK_EVENT_LISTENER);
    cedarServerHostResource.add(SystemComponent.ADMIN_TOOL);

    Set<SystemComponent> cedarPortArtifact = componentsOf(CedarEnvironmentVariable.CEDAR_ARTIFACT_HTTP_PORT);
    componentsOf(CedarEnvironmentVariable.CEDAR_ARTIFACT_SERVICE_API_KEY).addAll(Set.of(
        SystemComponent.SERVER_ARTIFACT, SystemComponent.SERVER_RESOURCE, SystemComponent.SERVER_WORKER));
    componentsOf(CedarEnvironmentVariable.CEDAR_ARTIFACT_SERVICE_PREVIOUS_API_KEY)
        .add(SystemComponent.SERVER_ARTIFACT);
    cedarPortArtifact.add(SystemComponent.SERVER_ARTIFACT);
    cedarPortArtifact.add(SystemComponent.SERVER_RESOURCE);
    cedarPortArtifact.add(SystemComponent.SERVER_WORKER);
    cedarPortArtifact.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarAdminPortArtifact = componentsOf(CedarEnvironmentVariable.CEDAR_ARTIFACT_ADMIN_PORT);
    cedarAdminPortArtifact.add(SystemComponent.SERVER_ARTIFACT);
    cedarAdminPortArtifact.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarServerHostArtifact = componentsOf(CedarEnvironmentVariable.CEDAR_ARTIFACT_SERVER_HOST);
    cedarServerHostArtifact.add(SystemComponent.SERVER_WORKER);
    cedarServerHostArtifact.add(SystemComponent.SERVER_RESOURCE);
    cedarServerHostArtifact.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarHttpPortTerminology = componentsOf(CedarEnvironmentVariable.CEDAR_TERMINOLOGY_HTTP_PORT);
    cedarHttpPortTerminology.add(SystemComponent.SERVER_TERMINOLOGY);
    cedarHttpPortTerminology.add(SystemComponent.SERVER_MONITOR);
    // The resource server resolves every controlled-term constraint to its current version through
    // the terminology server when a template is published. Undeclared, the two variables that say
    // where that server is were simply absent from the containerized resource server, and the freeze
    // walk had nothing to ask: it pinned every constraint to null instead of failing, which a
    // published artifact then carries silently. Declaring them makes the absence fatal at startup
    // and visible to ops/checks/check_docker_env.py, which asks this descriptor what each server needs.
    cedarHttpPortTerminology.add(SystemComponent.SERVER_RESOURCE);
    // The artifact server asks the terminology server whether each controlled-term value of a write
    // is permitted by its field, and asks the bridge about each external-authority identifier.
    // Undeclared, the host was held back and the port took the placeholder 0, so the address the
    // artifact server built for either service could not be requested. Every check then answered
    // "unavailable", which a save tolerates, and nothing reported that no check had ever been made.
    cedarHttpPortTerminology.add(SystemComponent.SERVER_ARTIFACT);
    Set<SystemComponent> cedarAdminPortTerminology = componentsOf(CedarEnvironmentVariable.CEDAR_TERMINOLOGY_ADMIN_PORT);
    cedarAdminPortTerminology.add(SystemComponent.SERVER_TERMINOLOGY);
    cedarAdminPortTerminology.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarServerHostTerminology = componentsOf(CedarEnvironmentVariable.CEDAR_TERMINOLOGY_SERVER_HOST);
    cedarServerHostTerminology.add(SystemComponent.SERVER_MONITOR);
    cedarServerHostTerminology.add(SystemComponent.SERVER_RESOURCE);
    cedarServerHostTerminology.add(SystemComponent.SERVER_ARTIFACT);

    Set<SystemComponent> cedarHttpPortWorker = componentsOf(CedarEnvironmentVariable.CEDAR_WORKER_HTTP_PORT);
    cedarHttpPortWorker.add(SystemComponent.SERVER_WORKER);
    cedarHttpPortWorker.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarAdminPortWorker = componentsOf(CedarEnvironmentVariable.CEDAR_WORKER_ADMIN_PORT);
    cedarAdminPortWorker.add(SystemComponent.SERVER_WORKER);
    cedarAdminPortWorker.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarServerHostWorker = componentsOf(CedarEnvironmentVariable.CEDAR_WORKER_SERVER_HOST);
    cedarServerHostWorker.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarTestUser1Id = componentsOf(CedarEnvironmentVariable.CEDAR_TEST_USER1_ID);
    cedarTestUser1Id.add(SystemComponent.SERVER_ARTIFACT);
    cedarTestUser1Id.add(SystemComponent.SERVER_TERMINOLOGY);
    cedarTestUser1Id.add(SystemComponent.SERVER_MESSAGING);
    cedarTestUser1Id.add(SystemComponent.SERVER_USER);
    cedarTestUser1Id.add(SystemComponent.SERVER_GROUP);
    cedarTestUser1Id.add(SystemComponent.SERVER_RESOURCE);

    Set<SystemComponent> cedarTestUser2Id = componentsOf(CedarEnvironmentVariable.CEDAR_TEST_USER2_ID);
    cedarTestUser2Id.add(SystemComponent.SERVER_ARTIFACT);
    cedarTestUser2Id.add(SystemComponent.SERVER_MESSAGING);
    cedarTestUser2Id.add(SystemComponent.SERVER_USER);
    cedarTestUser2Id.add(SystemComponent.SERVER_GROUP);
    cedarTestUser2Id.add(SystemComponent.SERVER_RESOURCE);

    Set<SystemComponent> cedarTrustedFolders = componentsOf(CedarEnvironmentVariable.CEDAR_TRUSTED_FOLDERS);
    cedarTrustedFolders.add(SystemComponent.SERVER_WORKER);
    cedarTrustedFolders.add(SystemComponent.SERVER_RESOURCE);

    Set<SystemComponent> rorApiPrefix = componentsOf(CedarEnvironmentVariable.CEDAR_ROR_API_PREFIX);
    rorApiPrefix.add(SystemComponent.SERVER_BRIDGE);

    Set<SystemComponent> orcidTokenPrefix = componentsOf(CedarEnvironmentVariable.CEDAR_ORCID_TOKEN_PREFIX);
    orcidTokenPrefix.add(SystemComponent.SERVER_BRIDGE);

    Set<SystemComponent> orcidApiPrefix = componentsOf(CedarEnvironmentVariable.CEDAR_ORCID_API_PREFIX);
    orcidApiPrefix.add(SystemComponent.SERVER_BRIDGE);

    Set<SystemComponent> orcidApiClientId = componentsOf(CedarEnvironmentVariable.CEDAR_ORCID_API_CLIENT_ID);
    orcidApiClientId.add(SystemComponent.SERVER_BRIDGE);

    Set<SystemComponent> orcidApiClientSecret = componentsOf(CedarEnvironmentVariable.CEDAR_ORCID_API_CLIENT_SECRET);
    orcidApiClientSecret.add(SystemComponent.SERVER_BRIDGE);

    Set<SystemComponent> compToxApiPrefix = componentsOf(CedarEnvironmentVariable.CEDAR_COMP_TOX_API_PREFIX);
    compToxApiPrefix.add(SystemComponent.SERVER_BRIDGE);

    Set<SystemComponent> compToxApiKey = componentsOf(CedarEnvironmentVariable.CEDAR_COMP_TOX_API_KEY);
    compToxApiKey.add(SystemComponent.SERVER_BRIDGE);

    Set<SystemComponent> rridApiKey = componentsOf(CedarEnvironmentVariable.CEDAR_RRID_API_KEY);
    rridApiKey.add(SystemComponent.SERVER_BRIDGE);

    Set<SystemComponent> pubMedApiKey = componentsOf(CedarEnvironmentVariable.CEDAR_PUBMED_API_KEY);
    pubMedApiKey.add(SystemComponent.SERVER_BRIDGE);

    Set<SystemComponent> cedarHttpPortOpenview = componentsOf(CedarEnvironmentVariable.CEDAR_OPENVIEW_HTTP_PORT);
    cedarHttpPortOpenview.add(SystemComponent.SERVER_OPENVIEW);
    cedarHttpPortOpenview.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarAdminPortOpenview = componentsOf(CedarEnvironmentVariable.CEDAR_OPENVIEW_ADMIN_PORT);
    cedarAdminPortOpenview.add(SystemComponent.SERVER_OPENVIEW);
    cedarAdminPortOpenview.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarServerHostOpenview = componentsOf(CedarEnvironmentVariable.CEDAR_OPENVIEW_SERVER_HOST);
    cedarServerHostOpenview.add(SystemComponent.SERVER_MONITOR);

    Set<SystemComponent> cedarHttpPortMonitor = componentsOf(CedarEnvironmentVariable.CEDAR_MONITOR_HTTP_PORT);
    cedarHttpPortMonitor.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarAdminPortMonitor = componentsOf(CedarEnvironmentVariable.CEDAR_MONITOR_ADMIN_PORT);
    cedarAdminPortMonitor.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarServerHostMonitor = componentsOf(CedarEnvironmentVariable.CEDAR_MONITOR_SERVER_HOST);
    cedarServerHostMonitor.add(SystemComponent.SERVER_MONITOR);


    Set<SystemComponent> cedarHttpPortBridge = componentsOf(CedarEnvironmentVariable.CEDAR_BRIDGE_HTTP_PORT);
    cedarHttpPortBridge.add(SystemComponent.SERVER_BRIDGE);
    cedarHttpPortBridge.add(SystemComponent.SERVER_MONITOR);
    cedarHttpPortBridge.add(SystemComponent.SERVER_ARTIFACT);
    Set<SystemComponent> cedarAdminPortBridge = componentsOf(CedarEnvironmentVariable.CEDAR_BRIDGE_ADMIN_PORT);
    cedarAdminPortBridge.add(SystemComponent.SERVER_BRIDGE);
    cedarAdminPortBridge.add(SystemComponent.SERVER_MONITOR);
    Set<SystemComponent> cedarServerHostBridge = componentsOf(CedarEnvironmentVariable.CEDAR_BRIDGE_SERVER_HOST);
    cedarServerHostBridge.add(SystemComponent.SERVER_MONITOR);
    cedarServerHostBridge.add(SystemComponent.SERVER_ARTIFACT);

    // The worker runs the three log aggregation jobs, and every knob they read is optional, so the
    // worker still boots on a host that sets none of them.
    for (CedarEnvironmentVariable logVariable : new CedarEnvironmentVariable[]{
        CedarEnvironmentVariable.CEDAR_LOG_LIVE_AGG_ENABLED,
        CedarEnvironmentVariable.CEDAR_LOG_LIVE_AGG_BATCH,
        CedarEnvironmentVariable.CEDAR_LOG_LIVE_AGG_PAUSE_MS,
        CedarEnvironmentVariable.CEDAR_LOG_LIVE_AGG_POLL_MS,
        CedarEnvironmentVariable.CEDAR_LOG_LIVE_AGG_MARGIN_HOURS,
        CedarEnvironmentVariable.CEDAR_LOG_BACKFILL_ENABLED,
        CedarEnvironmentVariable.CEDAR_LOG_BACKFILL_BATCH,
        CedarEnvironmentVariable.CEDAR_LOG_BACKFILL_PAUSE_MS,
        CedarEnvironmentVariable.CEDAR_LOG_BACKFILL_WINDOW_UTC,
        CedarEnvironmentVariable.CEDAR_LOG_PRUNE_ENABLED,
        CedarEnvironmentVariable.CEDAR_LOG_PRUNE_RETENTION_DAYS,
        CedarEnvironmentVariable.CEDAR_LOG_PRUNE_BATCH,
        CedarEnvironmentVariable.CEDAR_LOG_PRUNE_PAUSE_MS,
        CedarEnvironmentVariable.CEDAR_LOG_PRUNE_IDLE_MS,
        CedarEnvironmentVariable.CEDAR_LOG_QUEUE_MAX_DEAD_LETTER}) {
      componentsOf(logVariable).add(SystemComponent.SERVER_WORKER);
    }

    // The Cypher log filter is the exception among the log variables: it is read on the enqueue path,
    // which every service has, rather than by the worker's jobs. A host that sets it for the worker
    // alone would still log the excluded queries from the other services.
    componentsOf(CedarEnvironmentVariable.CEDAR_LOG_CYPHER_EXCLUDED_METHODS)
        .addAll(allMicroservices);

    // The pending ceiling acts where a message is enqueued too, so every service reads it.
    componentsOf(CedarEnvironmentVariable.CEDAR_LOG_QUEUE_MAX_PENDING)
        .addAll(allMicroservices);

    // Every service resolves the API key on its own request path and so keeps its own cache of the
    // answer. Declared for all of them, because a value set for one leaves the rest on the default.
    componentsOf(CedarEnvironmentVariable.CEDAR_API_KEY_CACHE_TTL_SECONDS)
        .addAll(allMicroservices);

    // Keycloak the server. Nothing in a JVM resolves these — Keycloak reads them itself — so they
    // appear on the environment page as declarations without values, like the frontends.
    for (CedarEnvironmentVariable keycloakVariable : new CedarEnvironmentVariable[]{
        CedarEnvironmentVariable.CEDAR_KEYCLOAK_HOST,
        CedarEnvironmentVariable.CEDAR_KEYCLOAK_HTTP_PORT,
        CedarEnvironmentVariable.CEDAR_KEYCLOAK_HTTPS_PORT,
        CedarEnvironmentVariable.CEDAR_KEYCLOAK_ADMIN_USER,
        CedarEnvironmentVariable.CEDAR_KEYCLOAK_ADMIN_PASSWORD,
        CedarEnvironmentVariable.CEDAR_KEYCLOAK_MYSQL_HOST,
        CedarEnvironmentVariable.CEDAR_KEYCLOAK_MYSQL_PORT,
        CedarEnvironmentVariable.CEDAR_KEYCLOAK_MYSQL_DB,
        CedarEnvironmentVariable.CEDAR_KEYCLOAK_MYSQL_USER,
        CedarEnvironmentVariable.CEDAR_KEYCLOAK_MYSQL_PASSWORD,
        CedarEnvironmentVariable.CEDAR_HOME,
        CedarEnvironmentVariable.CEDAR_HOST}) {
      componentsOf(keycloakVariable).add(SystemComponent.KEYCLOAK_SERVER);
    }

    // The infrastructure layer, mapped from what each component's own files actually reference:
    // cedar-docker-build/cedar-infra-*/ for the container images, the nginx config includes, and the
    // profile scripts that generate certificates.
    for (CedarEnvironmentVariable v : new CedarEnvironmentVariable[]{
        CedarEnvironmentVariable.CEDAR_HOST,
        CedarEnvironmentVariable.CEDAR_NGINX_HOST,
        CedarEnvironmentVariable.CEDAR_NGINX_HTTP_PORT,
        CedarEnvironmentVariable.CEDAR_NGINX_HTTPS_PORT,
        CedarEnvironmentVariable.CEDAR_MICROSERVICE_HOST,
        CedarEnvironmentVariable.CEDAR_KEYCLOAK_HOST,
        CedarEnvironmentVariable.CEDAR_FRONTEND_EDITOR_HOST,
        CedarEnvironmentVariable.CEDAR_FRONTEND_EDITOR_PORT,
        CedarEnvironmentVariable.CEDAR_FRONTEND_WORKSPACE_HOST,
        CedarEnvironmentVariable.CEDAR_FRONTEND_WORKSPACE_PORT,
        CedarEnvironmentVariable.CEDAR_FRONTEND_DESIGNER_HOST,
        CedarEnvironmentVariable.CEDAR_FRONTEND_DESIGNER_PORT,
        CedarEnvironmentVariable.CEDAR_FRONTEND_OPENVIEW_HOST,
        CedarEnvironmentVariable.CEDAR_FRONTEND_OPENVIEW_PORT,
        CedarEnvironmentVariable.CEDAR_FRONTEND_CONTENT_HOST,
        CedarEnvironmentVariable.CEDAR_FRONTEND_CONTENT_PORT,
        CedarEnvironmentVariable.CEDAR_FRONTEND_MONITORING_HOST,
        CedarEnvironmentVariable.CEDAR_FRONTEND_MONITORING_PORT,
        CedarEnvironmentVariable.CEDAR_FRONTEND_BRIDGING_HOST,
        CedarEnvironmentVariable.CEDAR_FRONTEND_BRIDGING_PORT}) {
      componentsOf(v).add(SystemComponent.INFRA_NGINX);
    }

    for (CedarEnvironmentVariable v : new CedarEnvironmentVariable[]{
        CedarEnvironmentVariable.CEDAR_MONGO_HOST,
        CedarEnvironmentVariable.CEDAR_MONGO_PORT,
        CedarEnvironmentVariable.CEDAR_MONGO_ROOT_USER_NAME,
        CedarEnvironmentVariable.CEDAR_MONGO_ROOT_USER_PASSWORD,
        CedarEnvironmentVariable.CEDAR_MONGO_APP_USER_NAME,
        CedarEnvironmentVariable.CEDAR_MONGO_APP_USER_PASSWORD,
        CedarEnvironmentVariable.CEDAR_MONGO_APP_DATABASE_NAME}) {
      componentsOf(v).add(SystemComponent.INFRA_MONGO);
    }

    // One variable, and it is the root password. MySQL's image provisions the per-database accounts the
    // services declare separately.
    componentsOf(CedarEnvironmentVariable.CEDAR_MYSQL_ROOT_PASSWORD).add(SystemComponent.INFRA_MYSQL);

    for (CedarEnvironmentVariable v : new CedarEnvironmentVariable[]{
        CedarEnvironmentVariable.CEDAR_HOST,
        CedarEnvironmentVariable.CEDAR_NEO4J_HOST,
        CedarEnvironmentVariable.CEDAR_NEO4J_HOME,
        CedarEnvironmentVariable.CEDAR_NEO4J_BOLT_PORT,
        CedarEnvironmentVariable.CEDAR_NEO4J_REST_PORT,
        CedarEnvironmentVariable.CEDAR_NEO4J_USER_NAME,
        CedarEnvironmentVariable.CEDAR_NEO4J_USER_PASSWORD,
        CedarEnvironmentVariable.CEDAR_ADMIN_USER_API_KEY}) {
      componentsOf(v).add(SystemComponent.INFRA_NEO4J);
    }

    for (CedarEnvironmentVariable v : new CedarEnvironmentVariable[]{
        CedarEnvironmentVariable.CEDAR_CA_HOME,
        CedarEnvironmentVariable.CEDAR_CA_PASSWORD,
        CedarEnvironmentVariable.CEDAR_CA_COMMON_NAME,
        CedarEnvironmentVariable.CEDAR_CA_COUNTRY,
        CedarEnvironmentVariable.CEDAR_CA_STATE,
        CedarEnvironmentVariable.CEDAR_CA_LOC,
        CedarEnvironmentVariable.CEDAR_CA_ORG,
        CedarEnvironmentVariable.CEDAR_CA_ORG_UNIT,
        CedarEnvironmentVariable.CEDAR_CA_EMAIL}) {
      componentsOf(v).add(SystemComponent.INFRA_CA);
    }

    for (CedarEnvironmentVariable v : new CedarEnvironmentVariable[]{
        CedarEnvironmentVariable.CEDAR_NET_GATEWAY,
        CedarEnvironmentVariable.CEDAR_NET_SUBNET}) {
      componentsOf(v).add(SystemComponent.INFRA_DOCKER);
    }

    // Every microservice reads this when it configures CORS, so it is declared by all of them. Optional
    // because the code falls back to "*" when it is unset.
    componentsOf(CedarEnvironmentVariable.CEDAR_CORS_ALLOWED_ORIGINS).addAll(allMicroservices);

    // The terminology server's local ontology store, handed to it as -D properties by the service
    // script when a catalog is configured.
    for (CedarEnvironmentVariable v : new CedarEnvironmentVariable[]{
        CedarEnvironmentVariable.CEDAR_TERMINOLOGY_LOCAL_ONTOLOGIES,
        CedarEnvironmentVariable.CEDAR_TERMINOLOGY_LOCAL_ROOTS_ONTOLOGIES,
        CedarEnvironmentVariable.CEDAR_TERMINOLOGY_LOCAL_ONLY}) {
      componentsOf(v).add(SystemComponent.SERVER_TERMINOLOGY);
    }

    // The caDSR importer, and the production cron that drives it.
    for (CedarEnvironmentVariable v : new CedarEnvironmentVariable[]{
        CedarEnvironmentVariable.CEDAR_NCI_CADSR_FTP_HOST,
        CedarEnvironmentVariable.CEDAR_NCI_CADSR_FTP_USER,
        CedarEnvironmentVariable.CEDAR_NCI_CADSR_FTP_PASSWORD,
        CedarEnvironmentVariable.CEDAR_NCI_CADSR_FTP_CDES_DIRECTORY,
        CedarEnvironmentVariable.CEDAR_NCI_CADSR_FTP_CLASSIFICATIONS_DIRECTORY,
        CedarEnvironmentVariable.CEDAR_CDE_FOLDER_ID}) {
      componentsOf(v).add(SystemComponent.CADSR_TOOL);
    }

    // cedarcli.
    for (CedarEnvironmentVariable v : new CedarEnvironmentVariable[]{
        CedarEnvironmentVariable.CEDAR_HOME,
        CedarEnvironmentVariable.CEDAR_DEVELOP_HOME,
        CedarEnvironmentVariable.CEDAR_UTIL_BIN,
        CedarEnvironmentVariable.CEDAR_DEV_BUILD_FRONTENDS,
        CedarEnvironmentVariable.CEDAR_VERSION,
        CedarEnvironmentVariable.CEDAR_VERSION_MODIFIER}) {
      componentsOf(v).add(SystemComponent.CEDAR_CLI);
    }

    // Every component validates the same YAML, including tools without HTTP admission.
    // Declare these optional settings everywhere so numeric defaults are not replaced with zero.
    for (CedarEnvironmentVariable variable : CedarEnvironmentVariable.values()) {
      if (variable.getName().startsWith("CEDAR_RATE_LIMIT_")
          || variable.getName().startsWith("CEDAR_HTTP_")
          || variable.getName().startsWith("CEDAR_VALUE_CONSTRAINTS_")) {
        componentsOf(variable).addAll(java.util.Arrays.asList(SystemComponent.values()));
      }
    }

    // Compute the reverse map
    componentToVariable = new LinkedHashMap<>();
    for (SystemComponent component : SystemComponent.values()) {
      Set<CedarEnvironmentVariable> variables = new LinkedHashSet<>();
      componentToVariable.put(component, variables);
      for (CedarEnvironmentVariable variable : CedarEnvironmentVariable.values()) {
        Set<SystemComponent> componentsForVariable = componentsOf(variable);
        if (componentsForVariable.contains(component)) {
          variables.add(variable);
        }
      }
    }
  }

  // Every variable receives a set before any component is added to one, so a miss is a defect here.
  private static Set<SystemComponent> componentsOf(CedarEnvironmentVariable variable) {
    Set<SystemComponent> components = variableToComponent.get(variable);
    if (components == null) {
      throw new IllegalStateException("No component set for " + variable);
    }
    return components;
  }

  public static Set<CedarEnvironmentVariable> getVariableNamesFor(SystemComponent useCase) {
    // The reverse map holds a set for every component, so a miss is a defect here.
    Set<CedarEnvironmentVariable> variables = componentToVariable.get(useCase);
    if (variables == null) {
      throw new IllegalStateException("No variable set for " + useCase);
    }
    return variables;
  }
}
