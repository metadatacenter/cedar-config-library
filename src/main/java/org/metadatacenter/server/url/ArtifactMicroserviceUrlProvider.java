package org.metadatacenter.server.url;

import org.jspecify.annotations.Nullable;
import org.metadatacenter.config.ServerConfig;
import org.metadatacenter.id.CedarArtifactId;
import org.metadatacenter.model.CedarResourceType;
import org.metadatacenter.util.http.UrlUtil;

import java.util.Optional;

import static org.metadatacenter.constant.CedarQueryParameters.QP_FORMAT;
import static org.metadatacenter.constant.CedarQueryParameters.QP_RESOURCE_TYPE;

public class ArtifactMicroserviceUrlProvider extends MicroserviceUrlProvider {

  protected static final String VALIDATE_COMMAND = "artifact-validations";

  private final org.metadatacenter.server.jsonld.@Nullable LinkedDataUtil identifiers;

  public ArtifactMicroserviceUrlProvider(ServerConfig server) {
    this(server, null);
  }

  public ArtifactMicroserviceUrlProvider(ServerConfig server, org.metadatacenter.server.jsonld.@Nullable LinkedDataUtil identifiers) {
    super(server.getBase(), server.getTimeouts());
    this.identifiers = identifiers;
  }

  public String getResourceType(CedarResourceType resourceType) {
    return base + resourceType.getPrefix();
  }

  public String getArtifactTypeWithId(CedarResourceType resourceType, String id, Optional<String> format) {
    String f = "";
    if (format.isPresent()) {
      f = "?" + QP_FORMAT + "=" + format.get();
    }
    return base + resourceType.getPrefix() + "/" + UrlUtil.urlEncode(identifiers == null ? id : identifiers.resourcePathId(resourceType, id)) + f;
  }

  public String getArtifactTypeWithId(CedarResourceType resourceType, CedarArtifactId id) {
    return getArtifactTypeWithId(resourceType, id.getId(), Optional.empty());
  }

  public String getValidateCommand(String resourceType) {
    return base + VALIDATE_COMMAND + "/" + UrlUtil.urlEncode(resourceType);
  }
}
