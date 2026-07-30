package ai.devops.assistant.jenkins.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import ai.devops.assistant.jenkins.JenkinsService;
import ai.devops.assistant.jenkins.model.BuildInfo;

@Component
public class BuildTools {
    
    private final JenkinsService jenkinsService;
    private final Logger logger = LoggerFactory.getLogger(BuildTools.class);

    public BuildTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    @Tool(
        name = "lastBuildInfo", 
        description = "Returns the last build info for a given jenkins job"
    )
    public BuildInfo lastBuildInfo(@ToolParam(description = "Job name") String job) {
        return jenkinsService.getBuildInfo(job,"lastBuild");
    }

    @Tool(
            name = "buildInfo",
            description = "Returns the build info for a specific build number of a given jenkins job"
    )
    public BuildInfo buildInfo(@ToolParam(description = "Job name") String job, @ToolParam(description = "Build number") String buildNumber) {
        return jenkinsService.getBuildInfo(job, buildNumber);
    }

    @Tool(
            name = "triggerBuild",
            description = "Trigger build of a given jenkins job"
    )
    public String triggerBuild(@ToolParam(description = "Job name") String job) {
        return jenkinsService.triggerBuild(job);
    }

    @Tool(
            name = "abortBuild",
            description = "Abort ongoing build (if any) of a given jenkins job"
    )
    public String abortBuild(@ToolParam(description = "Job name") String job) {
        return jenkinsService.abortBuild(job);
    }

    @Tool(
            name = "lastSuccessfulBuildInfo",
            description = "Returns the build information for the last successful build (if any) for a given jenkins job"
    )
    public BuildInfo lastSuccessfulBuildInfo(@ToolParam(description = "Job name") String job) {
        return jenkinsService.lastSuccessfulBuild(job);
    }

    @Tool(
            name = "lastFailedBuildInfo",
            description = "Returns the build information for the last failed build (if any) for a given jenkins job"
    )
    public BuildInfo lastFailedBuildInfo(@ToolParam(description = "Job name") String job) {
        return jenkinsService.lastFailedBuild(job);
    }

    @Tool(
            name = "lastCompletedBuildInfo",
            description = "Returns the build information for the last completed build (if any) for a given jenkins job"
    )
    public BuildInfo lastCompletedBuildInfo(@ToolParam(description = "Job name") String job) {
        return jenkinsService.lastCompletedBuild(job);
    }

}
