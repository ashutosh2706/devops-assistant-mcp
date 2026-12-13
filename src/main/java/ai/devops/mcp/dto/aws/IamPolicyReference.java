package ai.devops.mcp.dto.aws;

public record IamPolicyReference(
    String policyName,
    String policyArn
) {}
