package ai.devops.assistant.tools.k8s;

import ai.devops.assistant.service.KubernetesService;
import ai.devops.assistant.model.k8s.DeploymentInfo;
import ai.devops.assistant.model.k8s.DeploymentSummary;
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
            @NotBlank(message = "Namespace can't be blank")
            @Pattern(regexp = "^[a-z0-9]([-a-z0-9]*[a-z0-9])?$", message = "Invalid namespace")
            @ToolParam(description = "Kubernetes namespace")
            String namespace,
            @NotBlank(message = "Deployment name can't be blank")
            @Pattern(regexp = "^[a-z0-9]([-a-z0-9]*[a-z0-9])?$", message = "Invalid deployment name")
            @ToolParam(description = "Kubernetes deployment Name")
            String deployment) {
        return kubernetesService.getDeploymentInfo(namespace, deployment);
    }

    @Tool(
            name = "listAllDeployments",
            description = """
                    Retrieve a list of all Kubernetes Deployments in the specified namespace.
                    Returns deployment information for every Deployment in that namespace.
                    """
    )
    public List<DeploymentSummary> listAllDeployments(
            @NotBlank(message = "Namespace can't be blank")
            @Pattern(regexp = "^[a-z0-9]([-a-z0-9]*[a-z0-9])?$", message = "Invalid namespace")
            @ToolParam(description = "Kubernetes namespace")
            String namespace) {
        return kubernetesService.listDeployments(namespace);
    }
}
