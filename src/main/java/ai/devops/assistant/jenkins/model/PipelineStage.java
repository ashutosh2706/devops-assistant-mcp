package ai.devops.assistant.jenkins.model;

public record PipelineStage(
        String id,
        String stageName,
        String status,
        Long startTimeMillis,
        Long durationMillis,
        Long pauseDurationMillis,
        String error
) {
}
