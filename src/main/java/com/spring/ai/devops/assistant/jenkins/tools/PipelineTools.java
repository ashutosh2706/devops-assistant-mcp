package com.spring.ai.devops.assistant.jenkins.tools;

import org.springframework.stereotype.Component;

import com.spring.ai.devops.assistant.jenkins.JenkinsService;

@Component
public class PipelineTools {
    
    private final JenkinsService jenkinsService;

    public PipelineTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    public void pipelineStages(String job) {}

    public void pipelineNodes(String job) {}

    public void pipelineArtifacts(String job) {}

    public void pipelineParams(String job) {}
}
