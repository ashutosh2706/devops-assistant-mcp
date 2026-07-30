package ai.devops.assistant.jenkins;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import ai.devops.assistant.jenkins.model.BuildInfo;
import ai.devops.assistant.jenkins.model.HealthReport;
import ai.devops.assistant.jenkins.model.JobInfo;

@Component
public class JenkinsService {
    
    private final JenkinsClient jenkinsClient;
    private final Logger logger = LoggerFactory.getLogger(JenkinsService.class);

    public JenkinsService(JenkinsClient jenkinsClient) {
        this.jenkinsClient = jenkinsClient;
    }

    public BuildInfo getBuildInfo(String job, String buildNumber) {
        JsonNode json = jenkinsClient.getBuildInfo(
            job,
            buildNumber,
            "number,duration,result,timestamp,url,inProgress,previousBuild[number],nextBuild[number]"
        );

        logger.debug("Response: {}", json.toPrettyString());
        var nextBuild = json.path("nextBuild").get("number");
        var prevBuild = json.path("previousBuild").get("number");
        return new BuildInfo(
                job,
                json.path("url").asText(),
                json.path("number").asInt(),
                json.path("result").asText(),
                json.path("timestamp").asLong(),
                json.path("duration").asLong(),
                json.path("inProgress").asBoolean(),
                nextBuild == null ? null : nextBuild.asInt(),
                prevBuild == null ? null : prevBuild.asInt()
        );
    }


    public String triggerBuild(String job) {
        jenkinsClient.buildJob(job, null);
        return String.format("Build triggered for job [%s]", job);
    }

    public String abortBuild(String job) {
        jenkinsClient.abortJob(job);
        return String.format("Job [%s] build aborted.", job);
    }

    private BuildInfo emptyBuildInfo(JobInfo jobInfo) {
        return new BuildInfo(
                jobInfo.name(),
                jobInfo.url(),
                null,
                "NOT FOUND",
                null,
                null,
                null,
                null,
                null
        );
    }

    public BuildInfo lastSuccessfulBuild(String job) {
        JobInfo jobInfo = getJobInfo(job);
        int lastSuccessfulBuildNumber = jobInfo.lastSuccessfulBuildNumber();
        return lastSuccessfulBuildNumber == 0 ?
                emptyBuildInfo(jobInfo) :
                getBuildInfo(job, String.valueOf(lastSuccessfulBuildNumber));
    }

    public BuildInfo lastFailedBuild(String job) {
        JobInfo jobInfo = getJobInfo(job);
        int lastFailedBuildNumber = jobInfo.lastFailedBuildNumber();
        return lastFailedBuildNumber == 0 ?
                emptyBuildInfo(jobInfo) :
                getBuildInfo(job, String.valueOf(lastFailedBuildNumber));
    }

    public BuildInfo lastCompletedBuild(String job) {
        JobInfo jobInfo = getJobInfo(job);
        int lastCompletedBuildNumber = jobInfo.lastCompletedBuildNumber();
        return lastCompletedBuildNumber == 0 ?
                emptyBuildInfo(jobInfo) :
                getBuildInfo(job, String.valueOf(lastCompletedBuildNumber));
    }

    public JobInfo getJobInfo(String job) {
        JsonNode json = jenkinsClient.getJobInfo(
            job, 
            "name,description,url,firstBuild[number],lastBuild[number],healthReport,lastCompletedBuild[number],lastFailedBuild[number],lastStableBuild[number],lastSuccessfulBuild[number],lastUnstableBuild[number],lastUnsuccessfulBuild[number],nextBuildNumber,disabled,inQueue"
        );

        return new JobInfo(
            json.path("name").asText(), 
            json.path("description").asText(), 
            json.path("url").asText(), 
            json.path("firstBuild").path("number").asInt(), 
            json.path("lastBuild").path("number").asInt(),
            new HealthReport(json.path("healthReport").path("score").asInt(), json.path("healthReport").path("description").asText()), 
            json.path("lastCompletedBuild").path("number").asInt(), 
            json.path("lastFailedBuild").path("number").asInt(), 
            json.path("lastStableBuild").path("number").asInt(), 
            json.path("lastSuccessfulBuild").path("number").asInt(), 
            json.path("lastUnstableBuild").path("number").asInt(), 
            json.path("lastUnsuccessfulBuild").path("number").asInt(), 
            json.path("nextBuildNumber").asInt(), 
            json.path("disabled").asBoolean(), 
            json.path("inQueue").asBoolean());
    }


}
