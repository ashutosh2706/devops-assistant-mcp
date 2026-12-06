package ai.devops.mcp.dto.aws;

import java.time.Instant;

import ai.devops.mcp.Constants.AwsSecretStatus;

public record SecretMetadata(
        String account,
        String secretName,
        String arn,
        String description,
        String kmsKeyId,
        Boolean rotationEnabled,
        Instant createdDate,
        Instant lastChangedDate,
        Instant lastAccessedDate,
        AwsSecretStatus secretStatus
) {}
