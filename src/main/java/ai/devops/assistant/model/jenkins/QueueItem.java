package ai.devops.assistant.model.jenkins;

public record QueueItem(
        Integer queueId,
        Boolean blocked,
        String url,
        String name,
        String why,
        Boolean stuck,
        Long inQueueSince
) {
}
