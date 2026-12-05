package ai.devops.mcp.dto.jenkins;

public record HealthReport(
    Integer score,
    String description
) {}
