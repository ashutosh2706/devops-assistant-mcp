package ai.devops.assistant.jenkins.tools;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import ai.devops.assistant.jenkins.JenkinsService;

@Component
public class ConsoleLogTools {
    
    private final JenkinsService jenkinsService;

    public ConsoleLogTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    @Tool(
            name = "consoleLog",
            description = """
                    Returns Jenkins console log text for a specific job build.
                    Use this tool when you need the entire build console logs.
                    The logs provided by this tool are pre-processed to remove noise, redundant lines and other jenkins annotations.
                    To fetch the logs for a particular build, pass the corresponding buildNumber parameter.
                    To fetch the logs for the latest (last) build, use 'lastBuild' as the buildNumber.
                    """
    )
    public String consoleLog(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Jenkins job name") String job,
            @NotBlank
            @Pattern(regexp = "^(lastBuild|[1-9]\\d{0,9})$", message = "Invalid build number")
            @ToolParam(description = "Jenkins job build number") String buildNumber
    ) {
        return jenkinsService.consoleLog(job, buildNumber);
    }

    @Tool(
            name = "stageLog",
            description = """
                    Returns Jenkins console log text for a specific stage and for specific job build.
                    If the specified stage doesn't exist in the pipeline, it will return empty or blank text.
                    Use this tool when you need the build console log for a specific stage in pipeline.
                    The logs provided by this tool are pre-processed to remove noise, redundant lines and other jenkins annotations.
                    To fetch the logs for a specific stage pass the corresponding stage name along with the particular build number of the job.
                    To fetch the logs for the latest (last) build, use 'lastBuild' as the buildNumber.
                   """
    )
    public String stageLog(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,100}$", message = "Invalid job name")
            @ToolParam(description = "Jenkins job name")
            String job,
            @NotBlank
            @Pattern(regexp = "^(lastBuild|[1-9]\\d{0,9})$", message = "Invalid build number")
            @ToolParam(description = "Jenkins job build number")
            String buildNumber,
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._\\-/]{1,30}$", message = "Invalid stage name")
            @ToolParam(description = "Pipeline stage name")
            String stage) {
        return jenkinsService.stageLog(job, buildNumber, stage);
    }

}
