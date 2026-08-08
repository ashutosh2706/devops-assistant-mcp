package ai.devops.assistant.model.jenkins;

public record CauseAction(
    String description,
    String userId,
    String userName
) {}
