package ai.devops.mcp.config;

import ai.devops.mcp.tools.aws.SecretsManagerTools;
import ai.devops.mcp.tools.aws.IamTools;
import ai.devops.mcp.tools.jenkins.AgentTools;
import ai.devops.mcp.tools.jenkins.ConsoleLogTools;
import ai.devops.mcp.tools.jenkins.JobTools;
import ai.devops.mcp.tools.jenkins.PipelineTools;
import ai.devops.mcp.tools.jenkins.QueueTools;
import ai.devops.mcp.tools.k8s.DeploymentTools;
import ai.devops.mcp.tools.k8s.PodTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.devops.mcp.tools.jenkins.BuildTools;

@Configuration
public class ToolCallbackConfig {
    
    @Bean
    ToolCallbackProvider jenkinsBuildTools(BuildTools buildTools) {
        return MethodToolCallbackProvider.builder()
            .toolObjects(buildTools)
            .build();
    }

    @Bean
    ToolCallbackProvider jenkinsAgentTools(AgentTools tools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(tools)
                .build();
    }

    @Bean
    ToolCallbackProvider jenkinsJobTools(JobTools tools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(tools)
                .build();
    }

    @Bean
    ToolCallbackProvider jenkinsPipelineTools(PipelineTools tools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(tools)
                .build();
    }

    @Bean
    ToolCallbackProvider jenkinsQueueTools(QueueTools tools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(tools)
                .build();
    }

    @Bean
    ToolCallbackProvider jenkinsConsoleLogTools(ConsoleLogTools tools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(tools)
                .build();
    }

    @Bean
    ToolCallbackProvider k8sPodTools(PodTools tools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(tools)
                .build();
    }

    @Bean
    ToolCallbackProvider k8sDeploymentTools(DeploymentTools tools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(tools)
                .build();
    }

    @Bean
    ToolCallbackProvider awsSecretsManagerTools(SecretsManagerTools tools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(tools)
                .build();
    }

    @Bean
    ToolCallbackProvider awsIamTools(IamTools tools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(tools)
                .build();
    }
}
