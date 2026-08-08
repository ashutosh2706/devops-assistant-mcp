package ai.devops.assistant.tools.jenkins;

import ai.devops.assistant.model.jenkins.BuildState;
import ai.devops.assistant.model.jenkins.JobInfo;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import ai.devops.assistant.service.JenkinsService;
import ai.devops.assistant.model.jenkins.BuildInfo;

import java.util.List;


/**
 * Spring Managed Component.
 * Throws ToolExecutionException for custom runtime exceptions
 */
@Component
public class BuildTools {
    
    private final JenkinsService jenkinsService;
    private final Logger logger = LoggerFactory.getLogger(BuildTools.class);

    public BuildTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    @Tool(
        name = "lastBuildInfo", 
        description = "Returns the last build info for a given jenkins job."
    )
    public BuildInfo lastBuildInfo(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job
    ) {
        return jenkinsService.getBuildInfo(job,"lastBuild");
    }

    @Tool(
            name = "buildInfo",
            description = "Returns the build info for a specific build number of a given jenkins job"
    )
    public BuildInfo buildInfo(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job,
            @NotBlank(message = "Invalid build number")
            @Min(value = 1, message = "Build number must be positive and > 0")
            @ToolParam(description = "Build number") String buildNumber
    ) {
        return jenkinsService.getBuildInfo(job, buildNumber);
    }

    @Tool(
            name = "triggerBuild",
            description = "Trigger build of a given jenkins job"
    )
    public String triggerBuild(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job
    ) {
        return jenkinsService.triggerBuild(job);
    }

    @Tool(
            name = "abortBuild",
            description = "Abort ongoing build (if any) of a given jenkins job"
    )
    public String abortBuild(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job
    ) {
        return jenkinsService.abortBuild(job);
    }

    @Tool(
            name = "jobBuildHistory",
            description = "Returns the build history for a given jenkins job. Retrieves the most recent builds in descending order (newest first). The optional limit parameter specifies the maximum number of builds to return. If omitted, the default is 15."
    )
    public List<BuildInfo> jobBuildHistory(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job,
            @Min(value = 1, message = "Limit value must be positive and > 0")
            @ToolParam(description = "History limit", required = false) Integer limit
    ) {
        return jenkinsService.getJobBuildHistory(job, limit);
    }

    @Tool(
            name = "firstBuildInfo",
            description = "Returns the first build information for a given jenkins job"
    )
    public BuildInfo firstBuildInfo(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job
    ) {
        JobInfo jobInfo = jenkinsService.getJobInfo(job);
        return jenkinsService.getBuildInfo(job, String.valueOf(jobInfo.firstBuildNumber()));
    }

    @Tool(
            name = "lastSuccessfulBuildInfo",
            description = "Returns the build information for the last successful build (if any) for a given jenkins job"
    )
    public BuildInfo lastSuccessfulBuildInfo(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job
    ) {
        return jenkinsService.getBuildState(job, BuildState.SUCCESSFUL);
    }

    @Tool(
            name = "lastFailedBuildInfo",
            description = "Returns the build information for the last failed build (if any) for a given jenkins job"
    )
    public BuildInfo lastFailedBuildInfo(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job) {
        return jenkinsService.getBuildState(job, BuildState.FAILED);
    }

    @Tool(
            name = "lastCompletedBuildInfo",
            description = "Returns the build information for the last completed build (if any) for a given jenkins job"
    )
    public BuildInfo lastCompletedBuildInfo(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job) {
        return jenkinsService.getBuildState(job, BuildState.COMPLETED);
    }

    @Tool(
            name = "lastStableBuildInfo",
            description = "Returns the build information for the last stable build (if any) for a given jenkins job"
    )
    public BuildInfo lastStableBuildInfo(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job) {
        return jenkinsService.getBuildState(job, BuildState.STABLE);
    }

    @Tool(
            name = "lastUnStableBuildInfo",
            description = "Returns the build information for the last unstable build (if any) for a given jenkins job"
    )
    public BuildInfo lastUnStableBuildInfo(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job) {
        return jenkinsService.getBuildState(job, BuildState.UNSTABLE);
    }

    @Tool(
            name = "lastUnSuccessfulBuildInfo",
            description = "Returns the build information for the last unsuccessful build (if any) for a given jenkins job"
    )
    public BuildInfo lastUnSuccessfulBuildInfo(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job) {
        return jenkinsService.getBuildState(job, BuildState.UNSUCCESSFUL);
    }
}
