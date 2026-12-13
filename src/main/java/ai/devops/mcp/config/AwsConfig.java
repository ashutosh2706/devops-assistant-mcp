package ai.devops.mcp.config;

import java.util.Map;
import java.util.Set;

import org.springframework.boot.context.properties.ConfigurationProperties;

import ai.devops.mcp.Constants.AwsTool;

@ConfigurationProperties(prefix = "aws")
public record AwsConfig(
    Map<String, AccountConfig> accounts,
    Governance governance
) {
    
    public record Governance(
        Map<String, GovernanceConfig> accounts
    ) {}

    public record AccountConfig(
        String id,
        String accessKeyId,
        String secretAccessKey,
        String sessionToken
    ) {}

    public record GovernanceConfig(
        boolean enabled,
        Set<AwsTool> allowedTools
    ) {}
}
