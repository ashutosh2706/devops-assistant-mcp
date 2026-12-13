package ai.devops.mcp.dto.aws;

import java.util.List;

public record IamRolePoliciesResponse(
    String account,
    String roleName,
    List<IamPolicyReference> policies
) {}
