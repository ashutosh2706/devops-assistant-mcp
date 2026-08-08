package ai.devops.assistant.tools.k8s;

import ai.devops.assistant.service.KubernetesService;
import ai.devops.assistant.model.k8s.V1PodInfo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PodTools {

    private final KubernetesService kubernetesService;

    public PodTools(KubernetesService kubernetesService) {
        this.kubernetesService = kubernetesService;
    }

    @Tool(
            name = "listAllPods",
            description = "Retrieve information about all Kubernetes Pods running in the specified namespace."
    )
    public List<V1PodInfo> listAllPods(
            @NotBlank(message = "Namespace can't be blank")
            @Pattern(regexp = "^[a-z0-9]([-a-z0-9]*[a-z0-9])?$", message = "Invalid namespace")
            @ToolParam(description = "Kubernetes namespace")
            String namespace) {
        return kubernetesService.listAllPods(namespace);
    }

    @Tool(
            name = "getPodLogs",
            description = "Retrieve logs from a container running in the specified Kubernetes Pod."
    )
    public String getPodLogs(
            @NotBlank(message = "Pod name can't be blank")
            @Pattern(regexp = "^[a-z0-9]([-a-z0-9]*[a-z0-9])?$", message = "Invalid pod name")
            @ToolParam(description = "Pod name")
            String pod,
            @NotBlank(message = "Namespace can't be blank")
            @Pattern(regexp = "^[a-z0-9]([-a-z0-9]*[a-z0-9])?$", message = "Invalid namespace")
            @ToolParam(description = "Kubernetes namespace")
            String namespace) {
        return kubernetesService.getPodLogs(pod, namespace);
    }
}
