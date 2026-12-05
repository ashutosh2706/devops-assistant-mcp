package ai.devops.mcp.dto.jenkins;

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
