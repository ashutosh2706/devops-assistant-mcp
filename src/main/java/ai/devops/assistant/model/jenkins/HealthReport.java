package ai.devops.assistant.model.jenkins;

public record HealthReport(
    Integer score,
    String description
) {}
