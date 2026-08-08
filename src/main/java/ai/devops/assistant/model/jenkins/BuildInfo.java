package ai.devops.assistant.model.jenkins;

public record BuildInfo(
    String job,
    String url,
    Integer buildNumber,
    String result,
    Long timeStamp,
    Long duration,
    Boolean inProgress,
    Integer nextBuildNumber,
    Integer previousBuildNumber
) {}
