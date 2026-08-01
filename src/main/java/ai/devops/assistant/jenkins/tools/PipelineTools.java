package ai.devops.assistant.jenkins.tools;

import org.springframework.stereotype.Component;

import ai.devops.assistant.jenkins.JenkinsService;

/**
 * Utilizes wfapi for providing more rich and contextful information to llm.
 * Specifically for pipelines
 * TODO: since both jobTool and pipeline tool is exposed, how llm will distinguish which tool to call.
 */
@Component
public class PipelineTools {
    
    private final JenkinsService jenkinsService;

    public PipelineTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    public void pipelineStages(String job) {}

    public void pipelineArtifacts(String job) {}

    public void pipelineStageLogs(String job, String stage) {}
}
