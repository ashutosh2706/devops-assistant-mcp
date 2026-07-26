package com.spring.ai.devops.assistant.jenkins.config;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.spring.ai.devops.assistant.jenkins.tools.BuildTools;

@Configuration
public class McpToolConfig {
    
    @Bean
    ToolCallbackProvider jenkinsBuildTools(BuildTools buildTools) {
        return MethodToolCallbackProvider.builder()
            .toolObjects(buildTools)
            .build();
    }
}
