package ai.devops.assistant.jenkins.config;

import ai.devops.assistant.jenkins.tools.ConsoleLogTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.devops.assistant.jenkins.tools.BuildTools;

@Configuration
public class McpToolConfig {
    
    @Bean
    ToolCallbackProvider jenkinsBuildTools(BuildTools buildTools) {
        return MethodToolCallbackProvider.builder()
            .toolObjects(buildTools)
            .build();
    }

    @Bean
    ToolCallbackProvider jenkinsConsoleLogTools(ConsoleLogTools consoleLogTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(consoleLogTools)
                .build();
    }
}
