package ai.devops.assistant.k8s.model;

import java.util.List;
import java.util.Map;

public record DeploymentInfo(
        String name,
        String namespace,
        Integer replicas,
        Integer availableReplicas,
        Integer readyReplicas,
        String strategy,
        List<ContainerInfo> containers,
        Map<String, String> labels
) {
}
