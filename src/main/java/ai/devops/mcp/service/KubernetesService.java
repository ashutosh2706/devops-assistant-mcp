package ai.devops.mcp.service;

import ai.devops.mcp.client.KubernetesClient;
import ai.devops.mcp.dto.k8s.ContainerInfo;
import ai.devops.mcp.dto.k8s.DeploymentInfo;
import ai.devops.mcp.dto.k8s.DeploymentSummary;
import ai.devops.mcp.dto.k8s.V1PodInfo;
import io.kubernetes.client.openapi.models.V1Container;
import io.kubernetes.client.openapi.models.V1ContainerPort;
import io.kubernetes.client.openapi.models.V1ContainerStatus;
import io.kubernetes.client.openapi.models.V1Deployment;
import io.kubernetes.client.openapi.models.V1EnvVar;
import io.kubernetes.client.openapi.models.V1ObjectMeta;
import io.kubernetes.client.openapi.models.V1Pod;
import io.kubernetes.client.openapi.models.V1PodSpec;
import io.kubernetes.client.openapi.models.V1PodStatus;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class KubernetesService {

    private final KubernetesClient kubernetesClient;

    public KubernetesService(KubernetesClient kubernetesClient) {
        this.kubernetesClient = kubernetesClient;
    }

    public List<V1PodInfo> listAllPods(String namespace) {
        return kubernetesClient.getPods(namespace)
                .stream().map(this::toV1PodInfo).toList();
    }

    public DeploymentInfo getDeploymentInfo(String namespace, String deploymentName) {
        var v1Deployment = kubernetesClient.getV1Deployment(namespace, deploymentName);
        return toDeploymentInfo(v1Deployment);
    }

    public String getPodLogs(String podName, String namespace) {
        return kubernetesClient.podLogs(namespace, podName);
    }

    public List<DeploymentSummary> listDeployments(String namespace) {
        var v1deploymentList = kubernetesClient.deploymentList(namespace);
        return v1deploymentList.getItems()
                .stream()
                .map(this::toDeploymentSummary)
                .toList();
    }

    private DeploymentSummary toDeploymentSummary(V1Deployment deployment) {
        String image = deployment.getSpec()
                .getTemplate()
                .getSpec()
                .getContainers()
                .stream()
                .map(V1Container::getImage)
                .collect(Collectors.joining(", "));

        return new DeploymentSummary(
                deployment.getMetadata().getName(),
                deployment.getSpec().getReplicas(),
                deployment.getStatus().getReadyReplicas(),
                deployment.getStatus().getAvailableReplicas(),
                deployment.getSpec().getStrategy().getType(),
                image
        );
    }

    private DeploymentInfo toDeploymentInfo(V1Deployment deployment) {
        List<ContainerInfo> containers = deployment.getSpec()
                .getTemplate()
                .getSpec()
                .getContainers()
                .stream()
                .map(this::toContainerInfo)
                .toList();
        return new DeploymentInfo(
                deployment.getMetadata().getName(),
                deployment.getMetadata().getNamespace(),
                deployment.getStatus().getReplicas(),
                deployment.getStatus().getAvailableReplicas(),
                deployment.getStatus().getReadyReplicas(),
                deployment.getSpec().getStrategy().getType(),
                containers,
                deployment.getMetadata().getLabels()
        );
    }

    private ContainerInfo toContainerInfo(V1Container container) {
        List<Integer> ports = Optional.ofNullable(container.getPorts()).orElse(List.of())
                .stream()
                .map(V1ContainerPort::getContainerPort)
                .toList();

        List<String> env = Optional.ofNullable(container.getEnv()).orElse(List.of())
                .stream()
                .map(V1EnvVar::getName)
                .toList();

        return new ContainerInfo(container.getName(), container.getImage(), ports, env);
    }

    private V1PodInfo toV1PodInfo(V1Pod pod) {
        V1ObjectMeta meta = pod.getMetadata();
        V1PodStatus status = pod.getStatus();
        V1PodSpec spec = pod.getSpec();

        int readyContainers = 0, totalContainers = 0, restarts = 0;
        if (status != null && status.getContainerStatuses() != null) {
            totalContainers = status.getContainerStatuses().size();
            readyContainers = (int) status.getContainerStatuses()
                        .stream()
                        .filter(V1ContainerStatus::getReady)
                        .count();
            restarts = status.getContainerStatuses()
                        .stream()
                        .mapToInt(V1ContainerStatus::getRestartCount)
                        .sum();
        }

        String age="";
        if (meta != null && meta.getCreationTimestamp() != null) {
            age = formatAge(meta.getCreationTimestamp());
        }

        return new V1PodInfo(
                meta != null ? meta.getName() : null,
                meta != null ? meta.getNamespace() : null,
                status != null ? status.getPhase() : null,
                spec != null ? spec.getNodeName() : null,
                String.format("%s/%s", readyContainers, totalContainers),
                status != null ? status.getPodIP() : null,
                status != null ? status.getHostIP() : null,
                restarts,
                age
        );
    }


    private String formatAge(OffsetDateTime creationTime) {
        Duration duration = Duration.between(
                creationTime.toInstant(),
                java.time.Instant.now());

        long days = duration.toDays();
        if (days > 0) {
            return days + "d";
        }

        long hours = duration.toHours();
        if (hours > 0) {
            return hours + "h";
        }

        long minutes = duration.toMinutes();
        if (minutes > 0) {
            return minutes + "m";
        }

        long seconds = duration.getSeconds();
        return seconds + "s";
    }
}
