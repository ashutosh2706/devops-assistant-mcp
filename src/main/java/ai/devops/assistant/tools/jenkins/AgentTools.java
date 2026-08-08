package ai.devops.assistant.tools.jenkins;

import ai.devops.assistant.model.jenkins.Computer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import ai.devops.assistant.service.JenkinsService;

import java.util.List;

@Component
public class AgentTools {

    private final JenkinsService jenkinsService;

    public AgentTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    @Tool(
            name = "listAgents",
            description = "Lists all Agents (Nodes) configured in jenkins and their information."
    )
    public List<Computer.Info> listAgents() {
        return jenkinsService.listAllAgents();
    }

    @Tool(
            name = "agentInfo",
            description = "Returns the information for a given Agent (Node) which is configured in jenkins."
    )
    public Computer.MonitorData agentInfo(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,20}$", message = "Invalid agent name")
            @ToolParam(description = "Agent (Node) name") String agentName) {
        return jenkinsService.getAgentInfo(agentName);
    }
}
