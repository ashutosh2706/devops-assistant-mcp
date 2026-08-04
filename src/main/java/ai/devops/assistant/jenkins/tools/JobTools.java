package ai.devops.assistant.jenkins.tools;

import ai.devops.assistant.jenkins.model.BuildParam;
import ai.devops.assistant.jenkins.model.Folder;
import ai.devops.assistant.jenkins.model.JobInfo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import ai.devops.assistant.jenkins.JenkinsService;

import java.util.List;

/**
 * TODO: handle recursive folder traversal
 */
@Component
public class JobTools {
    
    private final JenkinsService jenkinsService;

    public JobTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    @Tool(
            name = "listAllJobs",
            description = "Returns a list of all the jenkins jobs present on the jenkins server. This list can be very long depending on the number of jenkins jobs present."
    )
    public void listAllJobs() {
        throw new RuntimeException("501 NOT IMPLEMENTED");
    }

    @Tool(
            name = "jobInfo",
            description = "Returns the complete information for a given jenkins job"
    )
    public JobInfo jobInfo(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job) {
        return jenkinsService.getJobInfo(job);
    }

    @Tool(
            name = "jobConfigXML",
            description = "Returns the complete Jenkins config.xml for the specified job. " +
                    "Use this to inspect or analyze the full job configuration, including pipeline definition, " +
                    "SCM settings, triggers, parameters, build steps, publishers, and plugin-specific configuration."
    )
    public String jobConfigXML(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job) {
        return jenkinsService.getJobConfig(job);
    }

    @Tool(
            name = "jobBuildParams",
            description = "Returns a list of the build parameters configured in the given jenkins job."
    )
    public List<BuildParam> jobBuildParams(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job) {
        return jenkinsService.getJobBuildParameters(job);
    }

    @Tool(
            name = "disableJob",
            description = "Disable a given jenkins job. This marks the job as disabled, preventing new builds from being triggered."
    )
    public String disableJob(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job) {
        return jenkinsService.disableJob(job);
    }

    @Tool(
            name = "enableJob",
            description = "Enable a given jenkins job. This marks the job as enabled, allowing new builds to be triggered."
    )
    public String enableJob(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Job name") String job) {
        return jenkinsService.enableJob(job);
    }

    @Tool(
            name = "listFolderItems",
            description = "Lists all the contents (pipelines, jobs, sub-folders) inside of a given folder name."
    )
    public Folder.Info listFolderItems(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid folder name")
            @ToolParam(description = "Folder name")
            String folderName) {
        return jenkinsService.getFolderContents(folderName);
    }

}
