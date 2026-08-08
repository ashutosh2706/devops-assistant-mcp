package ai.devops.assistant.k8s.tool;

import ai.devops.assistant.k8s.KubernetesService;
import ai.devops.assistant.k8s.model.DeploymentInfo;
import ai.devops.assistant.k8s.model.DeploymentSummary;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeploymentTools {

    private final KubernetesService kubernetesService;

    public DeploymentTools(KubernetesService kubernetesService) {
        this.kubernetesService = kubernetesService;
    }

    @Tool(
            name = "getDeploymentInfo",
            description = """
                    Retrieve detailed information about a Kubernetes Deployment.
                    Use this tool when a user asks about a deployment's status, replicas,
                    images, rollout state, creation time, resource configuration, or other
                    deployment details. Requires the namespace and deployment name.
                    """
    )
    public DeploymentInfo getDeploymentInfo(
            @NotBlank
            @Pattern(regexp = "^[a-z0-9]([-a-z0-9]*$)")
            @ToolParam(description = "Namespace")
            String namespace,
            @NotBlank
            @ToolParam(description = "Deployment Name")
            String deployment) {
        return kubernetesService.getDeploymentInfo(namespace, deployment);
    }

    public List<DeploymentSummary> listAllDeployments(String namespace) {
        return kubernetesService.listDeployments(namespace);
    }
}
