package ai.devops.assistant.jenkins.model;

import java.util.List;

public final class Folder {

    public record Info(
            String name,
            String url,
            String description,
            List<Job> jobs
    ) {}

    public record Job(
            String name,
            String url
    ) {}
}
