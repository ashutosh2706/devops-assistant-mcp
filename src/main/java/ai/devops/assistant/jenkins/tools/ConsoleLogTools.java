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
            name = "consoleLogText",
            description = """
                    Returns Jenkins console log text for a specific job build.
                    Use this tool when you need the entire build console logs.
                    The logs provided by this tool are pre-processed to remove noise, redundant lines and other jenkins annotations. 
                    
                    To fetch the logs for a particular build, pass the corresponding buildNumber parameter.
                    To fetch the logs for the latest (last) build, use 'lastBuild' as the buildNumber.
                    """
    )
    public String consoleLogText(
            @NotBlank
            @Pattern(regexp = "^[A-Za-z0-9._-]{1,100}$")
            @ToolParam(description = "Jenkins job name") String job,
            @NotBlank
            @ToolParam(description = "Jenkins job build number") String buildNumber
    ) {
        return jenkinsService.consoleLogText(job, buildNumber);
    }

    public void stageLogText(String job, Integer buildNumber, String stage) {

    }

}
