package ai.devops.mcp.dto.aws;

import java.time.Instant;

import ai.devops.mcp.Constants.AwsSecretStatus;

public record CreateSecretResponse(
    String account,
    String secretName,
    String arn,
    String versionId,
    AwsSecretStatus status,
    Instant createdDate
) {}
