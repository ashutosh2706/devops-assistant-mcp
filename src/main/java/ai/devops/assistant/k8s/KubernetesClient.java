package ai.devops.assistant.k8s;

import io.kubernetes.client.openapi.apis.CoreV1Api;
import org.springframework.stereotype.Component;

@Component
public class KubernetesClient {

    private final CoreV1Api coreV1Api;

    public KubernetesClient(CoreV1Api coreV1Api) {
        this.coreV1Api = coreV1Api;
    }

    
}
