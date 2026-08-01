package ai.devops.assistant.jenkins.tools;

import ai.devops.assistant.jenkins.model.QueueItem;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import ai.devops.assistant.jenkins.JenkinsService;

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
    public String cancelQueuedItem(@ToolParam(description = "QueueId of the job waiting in queue") String queueId) {
        return jenkinsService.cancelQueuedItem(queueId);
    }

}
