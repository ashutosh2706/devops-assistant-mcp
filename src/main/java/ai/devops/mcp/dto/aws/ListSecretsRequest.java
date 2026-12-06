package ai.devops.mcp.dto.aws;

public record ListSecretsRequest(
        String account,
        Integer pageSize,
        String nextToken,
        String namePrefix
) {}
