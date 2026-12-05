package ai.devops.mcp.dto.jenkins;

public record CauseAction(
    String description,
    String userId,
    String userName
) {}
