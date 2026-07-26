package com.spring.ai.devops.assistant.jenkins.tools;

import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.spring.ai.devops.assistant.jenkins.JenkinsService;
import com.spring.ai.devops.assistant.jenkins.model.BuildInfo;

@Component
public class BuildTools {
    
    private final JenkinsService jenkinsService;
    private final org.slf4j.Logger logger = LoggerFactory.getLogger(BuildTools.class);

    public BuildTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    @Tool(
        name = "lastBuildInfo", 
        description = "Returns the last build info for a given jenkins job"
    )
    public BuildInfo lastBuildInfo(@ToolParam(description = "Job name") String job) {
        return jenkinsService.getBuildInfo(job, "lastBuild");
    }

    @Tool(
        name = "buildInfo",
        description = "Returns build info for a specific build number for a given jenkins job"
    )
    public BuildInfo buildInfo(@ToolParam(description = "Job name") String job, @ToolParam(description = "Build number") String buildNumber) {
        return jenkinsService.getBuildInfo(job, buildNumber);
    }

    @Tool(
        name = "triggerBuild",
        description = "Trigger the build for a given jenkins job"
    )
    public String triggerBuild(@ToolParam(description = "Job name") String job) {
        return jenkinsService.triggerBuild(job);
    }

    public void abortBuild(@ToolParam(description = "Job name") String job) {}

    public void lastSuccessfulBuild(@ToolParam(description = "Job name") String job) {}

    public void lastFailedBuild(@ToolParam(description = "Job name") String job) {}

    public void lastCompletedBuild(@ToolParam(description = "Job name") String job) {}

}
