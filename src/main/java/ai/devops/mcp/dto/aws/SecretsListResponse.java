package ai.devops.mcp.dto.aws;

import java.util.List;

public record SecretsListResponse(
        List<SecretMetadata> secrets,
        String nextToken,
        boolean hasMore
) {}
