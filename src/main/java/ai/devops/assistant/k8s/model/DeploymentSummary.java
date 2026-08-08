package ai.devops.assistant.k8s.model;

public record DeploymentSummary(
        String name,
        Integer replicas,
        Integer readyReplicas,
        Integer availableReplicas,
        String strategy,
        String image
) {
}
