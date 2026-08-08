package ai.devops.assistant.k8s.model;

import java.util.List;

public record ContainerInfo(
        String name,
        String image,
        List<Integer> ports,
        List<String> envVariables
) {
}
