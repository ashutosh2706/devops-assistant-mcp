package com.spring.ai.devops.assistant.jenkins;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.spring.ai.devops.assistant.jenkins.model.BuildInfo;
import com.spring.ai.devops.assistant.jenkins.model.HealthReport;
import com.spring.ai.devops.assistant.jenkins.model.JobInfo;

@Component
public class JenkinsService {
    
    private final JenkinsClient jenkinsClient;

    public JenkinsService(JenkinsClient jenkinsClient) {
        this.jenkinsClient = jenkinsClient;
    }

    public BuildInfo getBuildInfo(String job, String buildNumber) {
        ResponseEntity<JsonNode> response = jenkinsClient.getBuildInfo(
            job, 
            buildNumber, 
            "number,duration,result,timestamp,url,inProgress,previousBuild,nextBuild"
        );

        if (response.getStatusCode().is4xxClientError()) {
            throw new RuntimeException(String.format("Job [%s] with build number [%s] doesn't exist.", job, buildNumber));
        } 

        if (response.getStatusCode().is5xxServerError()) {
            throw new RuntimeException("Internal Server Error");
        }

        JsonNode json = response.getBody();
        String nextBuild=null, prevBuild = String.valueOf(Integer.parseInt(buildNumber) - 1);
        if (!buildNumber.strip().equals("lastBuild")) {
            nextBuild = String.valueOf(Integer.parseInt(buildNumber) + 1);
        }

        return new BuildInfo(
            job,
            json.path("url").asText(), 
            json.path("number").asInt(), 
            json.path("result").asText(), 
            json.path("timestamp").asLong(), 
            json.path("duration").asLong(), 
            json.path("inProgress").asBoolean(),
            nextBuild,
            prevBuild
        );
    }


    public String triggerBuild(String job) {
        ResponseEntity<Void> response = jenkinsClient.buildJob(job, null);
        if (response.getStatusCode().is4xxClientError()) {
            throw new RuntimeException(String.format("Job [%s] with build number [%s] doesn't exist.", job));
        }

        if (response.getStatusCode().is5xxServerError()) {
            throw new RuntimeException("Internal Server Error");
        }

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
