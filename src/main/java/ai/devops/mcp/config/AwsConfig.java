package ai.devops.mcp.config;

import java.util.Map;
import java.util.Set;

import org.springframework.boot.context.properties.ConfigurationProperties;

import ai.devops.mcp.Constants.AwsTool;

@ConfigurationProperties(prefix = "aws")
public record AwsConfig(
    Profile profile,
    Governance governance
) {
    public record Profile(
        Map<String, AccountConfig> accounts
    ) {}

    public record Governance(
        Map<String, GovernanceConfig> accounts
    ) {}

    public record AccountConfig(
        String accessKeyId,
        String secretAccessKey,
        String region
    ) {}

    public record GovernanceConfig(
        boolean enabled,
        Set<AwsTool> allowedTools
    ) {}
}
