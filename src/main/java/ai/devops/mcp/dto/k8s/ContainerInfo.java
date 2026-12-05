package ai.devops.mcp.dto.k8s;

import java.util.List;

public record ContainerInfo(
        String name,
        String image,
        List<Integer> ports,
        List<String> envVariables
) {
}
