package ai.devops.assistant.tools.jenkins;

import ai.devops.assistant.model.jenkins.PipelineStage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import ai.devops.assistant.service.JenkinsService;

import java.util.List;

/**
 * Utilizes jenkins wfapi for providing more rich and contextful information to llm about pipeline jobs.
 * This api is Specifically for pipelines.
 */
@Component
public class PipelineTools {
    
    private final JenkinsService jenkinsService;

    public PipelineTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    @Tool(
            name = "pipelineStages",
            description = """
                    Returns the stages for a specific build of a Jenkins Pipeline job, including each stage's name, status, duration, and execution details.
                    This tool only supports Pipeline jobs. If the specified job is not a Pipeline job, an empty list is returned.
                    """
    )
    public List<PipelineStage> pipelineStages(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Jenkins job name") String job,
            @NotBlank
            @Positive(message = "Build number must be positive and non-zero")
            @ToolParam(description = "Build number of the pipeline run") Integer buildNumber
    ) {
        return jenkinsService.getPipelineStages(job, buildNumber);
    }

    @Tool(
            name = "failedPipelineStage",
            description = """
                    Returns the information for the first failed pipeline stage (if any) for a given build number of a jenkins job.
                    Returns null if the given jenkins job is not a pipeline style job.
                    """
    )
    public PipelineStage failedPipelineStage(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Jenkins job name") String job,
            @NotBlank
            @Positive(message = "Build number must be positive and non-zero")
            @ToolParam(description = "Build Number for the jenkins job") Integer buildNumber
    ) {
        return jenkinsService.failedPipelineStage(job, buildNumber);
    }

    public void pipelineArtifacts(String job) {
        throw new RuntimeException("501 NOT IMPLEMENTED");
    }
}
