package ai.devops.assistant.jenkins.model;

public record HealthReport(
    Integer score,
    String description
) {}
