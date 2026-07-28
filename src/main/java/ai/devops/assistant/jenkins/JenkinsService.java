package ai.devops.assistant.jenkins;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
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

        System.out.println(json.toPrettyString());

        return new BuildInfo(
                job,
                json.path("url").asText(),
                json.path("number").asInt(),
                json.path("result").asText(),
                json.path("timestamp").asLong(),
                json.path("duration").asLong(),
                json.path("inProgress").asBoolean(),
                json.path("nextBuild").path("number").asInt(),
                json.path("previousBuild").path("number").asInt()
        );
    }


    public String triggerBuild(String job) {
        ResponseEntity<Void> response = jenkinsClient.buildJob(job, null);
        return String.format("Build triggered for job [%s]", job);
    }

    public String abortBuild(String job) {
        ResponseEntity<Void> response = jenkinsClient.abortJob(job);

        if (response.getStatusCode().is4xxClientError()) {
            throw new RuntimeException(String.format("Job [%s] doesn't exist.", job));
        }
        if (response.getStatusCode().is5xxServerError()) {
            throw new RuntimeException("Internal Server Error");
        }

        return String.format("Job [%s] build aborted.", job);
    }


    public BuildInfo lastSuccessfulBuild(String job) {
        JobInfo jobInfo = getJobInfo(job);
        int lastSuccessfulBuildNumber = jobInfo.lastSuccessfulBuildNumber();
        return getBuildInfo(job, String.valueOf(lastSuccessfulBuildNumber));
    }

    public BuildInfo lastFailedBuild(String job) {
        JobInfo jobInfo = getJobInfo(job);
        int lastFailedBuildNumber = jobInfo.lastFailedBuildNumber();
        return getBuildInfo(job, String.valueOf(lastFailedBuildNumber));
    }

    public BuildInfo lastCompletedBuild(String job) {
        JobInfo jobInfo = getJobInfo(job);
        int lastCompletedBuildNumber = jobInfo.lastCompletedBuildNumber();
        return getBuildInfo(job, String.valueOf(lastCompletedBuildNumber));
    }

    public JobInfo getJobInfo(String job) {
        ResponseEntity<JsonNode> response = jenkinsClient.getJobInfo(
            job, 
            "name,description,url,firstBuild,lastBuild,healthReport,lastCompletedBuild,lastFailedBuild,lastStableBuild,lastSuccessfulBuild,lastUnstableBuild,lastUnsuccessfulBuild,nextBuildNumber,disabled,inQueue"
        );

        if (response.getStatusCode().is4xxClientError()) {
            throw new RuntimeException(String.format("Job [%s] doesn't exist.", job));
        } 

        if (response.getStatusCode().is5xxServerError()) {
            throw new RuntimeException("Internal Server Error");
        }

        JsonNode json = response.getBody();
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
