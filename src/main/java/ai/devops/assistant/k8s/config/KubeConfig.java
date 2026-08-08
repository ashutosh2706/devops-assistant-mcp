package ai.devops.assistant.k8s.config;

import io.kubernetes.client.openapi.ApiClient;
import io.kubernetes.client.openapi.apis.AppsV1Api;
import io.kubernetes.client.openapi.apis.CoreV1Api;
import io.kubernetes.client.util.ClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStreamReader;

@Configuration
public class KubeConfig {

    @Bean
    public ApiClient apiClient() throws IOException {
        ClassPathResource resource = new ClassPathResource("uat-eks-v128.conf");
        io.kubernetes.client.util.KubeConfig kubeConfig = io.kubernetes.client.util.KubeConfig.loadKubeConfig(
                new InputStreamReader(resource.getInputStream())
        );
        ApiClient client = ClientBuilder.kubeconfig(kubeConfig).build();
        io.kubernetes.client.openapi.Configuration.setDefaultApiClient(client);
        return client;
    }

    @Bean
    public CoreV1Api coreV1Api(ApiClient apiClient) {
        return new CoreV1Api(apiClient);
    }

    @Bean
    public AppsV1Api appsV1Api(ApiClient apiClient) {
        return new AppsV1Api(apiClient);
    }
}
