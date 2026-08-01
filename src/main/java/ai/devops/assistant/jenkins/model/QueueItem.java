package ai.devops.assistant.jenkins.model;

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
