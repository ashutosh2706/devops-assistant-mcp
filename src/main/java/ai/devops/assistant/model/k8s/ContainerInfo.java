package ai.devops.assistant.model.k8s;

import java.util.List;

public record ContainerInfo(
        String name,
        String image,
        List<Integer> ports,
        List<String> envVariables
) {
}
