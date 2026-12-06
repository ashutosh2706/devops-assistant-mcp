package ai.devops.mcp.dto.aws;

import java.util.List;

import ai.devops.mcp.Constants;

public record UpdateSecretResponse(
    String account,
    String secretArn,
    String versionId,
    List<String> addedKeys,
    List<String> updatedKeys,
    Constants.AwsSecretStatus status
) {}
