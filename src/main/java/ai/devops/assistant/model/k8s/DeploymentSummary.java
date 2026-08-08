package ai.devops.assistant.model.k8s;

public record DeploymentSummary(
        String name,
        Integer replicas,
        Integer readyReplicas,
        Integer availableReplicas,
        String strategy,
        String image
) {
}
