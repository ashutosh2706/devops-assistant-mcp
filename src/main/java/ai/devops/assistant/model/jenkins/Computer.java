package ai.devops.assistant.model.jenkins;

import java.util.List;

public final class Computer {

    public record Info(
            String displayName,
            List<String> assignedLabels,
            String description,
            Boolean offline,
            Boolean idle,
            Integer numExecutors,
            String offlineCauseReason
    ) {}

    public record MonitorData(
            Info info,
            List<Executor> executors,
            String availableMemory,
            String totalMemory,
            String availableDiskSpace,
            String totalDiskSpace,
            String architecture
    ) {}

    public record Executor(
            String fullDisplayName,
            String url
    ) {}
}
