package ai.devops.assistant.tools.jenkins;

import ai.devops.assistant.model.jenkins.QueueItem;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import ai.devops.assistant.service.JenkinsService;

import java.util.List;

@Component
public class QueueTools {
    
    private final JenkinsService jenkinsService;

    public QueueTools(JenkinsService jenkinsService) {
        this.jenkinsService = jenkinsService;
    }

    @Tool(
            name = "listAllQueuedJobs",
            description = "Lists all jobs which are currently in queue."
    )
    public List<QueueItem> listAllQueuedJobs() {
        return jenkinsService.listAllQueuedItems();
    }

    @Tool(
            name = "cancelQueuedItem",
            description = "Cancel a job which is waiting in queue by its queueId. If the job has already started building, this will have no effect."
    )
    public String cancelQueuedItem(
            @NotBlank
            @Positive(message = "QueueId must be positive and non-zero")
            @ToolParam(description = "QueueId of the job waiting in queue") Integer queueId) {
        return jenkinsService.cancelQueuedItem(queueId);
    }

}
