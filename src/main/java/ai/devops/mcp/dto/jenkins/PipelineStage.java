package ai.devops.mcp.dto.jenkins;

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
