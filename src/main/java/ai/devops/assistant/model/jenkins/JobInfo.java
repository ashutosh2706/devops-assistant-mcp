package ai.devops.assistant.model.jenkins;

public record JobInfo(
    String name,
    String description,
    String url,
    Integer firstBuildNumber,
    Integer lastBuildNumber,
    HealthReport healthReport,
    Integer lastCompletedBuildNumber,
    Integer lastFailedBuildNumber,
    Integer lastStableBuildNumber,
    Integer lastSuccessfulBuildNumber,
    Integer lastUnstableBuildNumber,
    Integer lastUnSuccessfulBuildNumber,
    Integer nextBuildNumber,
    Boolean disabled,
    Boolean inQueue
) {}
