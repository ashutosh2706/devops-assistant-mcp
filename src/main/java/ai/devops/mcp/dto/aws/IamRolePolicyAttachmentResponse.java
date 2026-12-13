package ai.devops.mcp.dto.aws;

public record IamRolePolicyAttachmentResponse(
    String account,
    String roleName,
    String policyName,
    String policyArn,
    String message
) {}
