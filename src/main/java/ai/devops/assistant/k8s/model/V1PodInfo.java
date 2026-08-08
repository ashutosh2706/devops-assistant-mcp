package ai.devops.assistant.k8s.model;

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
