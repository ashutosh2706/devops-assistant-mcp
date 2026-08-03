package ai.devops.assistant.jenkins.config;

import ai.devops.assistant.jenkins.tools.AgentTools;
import ai.devops.assistant.jenkins.tools.ConsoleLogTools;
import ai.devops.assistant.jenkins.tools.JobTools;
import ai.devops.assistant.jenkins.tools.PipelineTools;
import ai.devops.assistant.jenkins.tools.QueueTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.devops.assistant.jenkins.tools.BuildTools;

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
}
