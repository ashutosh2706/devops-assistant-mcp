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

//        try {
//            return jenkinsService.getBuildInfo(job,"lastBuild");
//        }
//        catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return null;
    }

    public BuildInfo buildInfo(@ToolParam(description = "Job name") String job, @ToolParam(description = "Build number") String buildNumber) {
        logger.debug("Tools call made to buildInfo");
        return jenkinsService.getBuildInfo(job, buildNumber);
    }

    public String triggerBuild(@ToolParam(description = "Job name") String job) {
        logger.debug("Tools call made to triggerBuild");
        return jenkinsService.triggerBuild(job);
    }

    public void abortBuild(@ToolParam(description = "Job name") String job) {}

    public void lastSuccessfulBuild(@ToolParam(description = "Job name") String job) {}

    public void lastFailedBuild(@ToolParam(description = "Job name") String job) {}

    public void lastCompletedBuild(@ToolParam(description = "Job name") String job) {}

}
