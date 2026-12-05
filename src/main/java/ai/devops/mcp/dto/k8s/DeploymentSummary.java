package ai.devops.mcp.dto.k8s;

public record DeploymentSummary(
        String name,
        Integer replicas,
        Integer readyReplicas,
        Integer availableReplicas,
        String strategy,
        String image
) {
}
