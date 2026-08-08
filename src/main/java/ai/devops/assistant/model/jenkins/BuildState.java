package ai.devops.assistant.model.jenkins;

import java.util.function.Function;

public enum BuildState {
    COMPLETED(JobInfo::lastCompletedBuildNumber),
    SUCCESSFUL(JobInfo::lastSuccessfulBuildNumber),
    STABLE(JobInfo::lastStableBuildNumber),
    FAILED(JobInfo::lastFailedBuildNumber),
    UNSTABLE(JobInfo::lastUnstableBuildNumber),
    UNSUCCESSFUL(JobInfo::lastUnSuccessfulBuildNumber);

    private final Function<JobInfo, Integer> extractor;

    BuildState(Function<JobInfo, Integer> extractor) {
        this.extractor = extractor;
    }

    public Integer getBuildStateNumber(JobInfo jobInfo) {
        return extractor.apply(jobInfo);
    }
}
