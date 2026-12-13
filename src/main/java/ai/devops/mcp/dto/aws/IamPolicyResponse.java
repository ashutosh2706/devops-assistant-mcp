package ai.devops.mcp.dto.aws;

import java.util.List;

public record IamPolicyResponse(
    String policyName,
    String policyArn,
    List<String> addedSecretArns,
    List<String> skippedSecretArns,
    String message
) {}
