package ai.devops.assistant.model.k8s;

public record V1PodInfo(
        String name,
        String namespace,
        String status,
        String node,
        String ready,
        String podIp,
        String hostIp,
        Integer restarts,
        String age
) {}
