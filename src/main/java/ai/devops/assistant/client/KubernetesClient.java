package ai.devops.assistant.client;

import io.kubernetes.client.openapi.ApiException;
import io.kubernetes.client.openapi.apis.AppsV1Api;
import io.kubernetes.client.openapi.apis.CoreV1Api;
import io.kubernetes.client.openapi.models.V1Deployment;
import io.kubernetes.client.openapi.models.V1DeploymentList;
import io.kubernetes.client.openapi.models.V1Pod;
import io.kubernetes.client.openapi.models.V1PodList;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class KubernetesClient {

    private final CoreV1Api coreV1Api;
    private final AppsV1Api appsV1Api;

    public KubernetesClient(CoreV1Api coreV1Api, AppsV1Api appsV1Api) {
        this.coreV1Api = coreV1Api;
        this.appsV1Api = appsV1Api;
    }

    public List<V1Pod> getPods(String namespace) {
        try {
            V1PodList podList = coreV1Api.listNamespacedPod(namespace).execute();
            return podList.getItems();
        } catch (ApiException e) {
            throw new RuntimeException("ApiException: ", e);
        }
    }

    public V1Deployment getV1Deployment(String namespace, String deploymentName) {
        try {
            return appsV1Api.readNamespacedDeployment(deploymentName, namespace).execute();
        } catch (ApiException e) {
            throw new RuntimeException("ApiException: ", e);
        }
    }

    public String podLogs(String namespace, String pod) {
        try {
            return coreV1Api.readNamespacedPodLog(pod, namespace).execute();
        } catch (ApiException e) {
            throw new RuntimeException("ApiException: ", e);
        }
    }

    public V1DeploymentList deploymentList(String namespace) {
        try {
            return appsV1Api.listNamespacedDeployment(namespace).execute();
        } catch (ApiException e) {
            throw new RuntimeException("ApiException: ", e);
        }
    }
}
