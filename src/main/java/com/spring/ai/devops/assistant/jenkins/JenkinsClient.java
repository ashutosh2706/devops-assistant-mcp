package com.spring.ai.devops.assistant.jenkins;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.spring.ai.devops.assistant.jenkins.config.JenkinsConfig;

@Component
public class JenkinsClient {
    
    private final RestClient restClient;
    private final Logger logger = LoggerFactory.getLogger(JenkinsClient.class);


    public JenkinsClient(JenkinsConfig jenkinsConfig) {
        this.restClient = RestClient.builder()
            .baseUrl(jenkinsConfig.url())
            .defaultHeaders(headers -> headers.setBasicAuth(
                jenkinsConfig.username(),
                jenkinsConfig.token()
            ))
            .build();
    }


    public ResponseEntity<JsonNode> getAllJobs() {
        return restClient.get()
            .uri("/api/json?tree=jobs[name,url]")
            .retrieve()
            .toEntity(JsonNode.class);
    }


    public ResponseEntity<JsonNode> getJobInfo(String jobName) {
        return restClient.get()
            .uri("/job/{job}/api/json", jobName)
            .retrieve()
            .toEntity(JsonNode.class);
    }


    public ResponseEntity<JsonNode> getJobInfo(String jobName, String queryParams) {
        return restClient.get()
            .uri("/job/{job}/api/json?tree={queryParams}", jobName, queryParams)
            .retrieve()
            .toEntity(JsonNode.class);
    }


    public ResponseEntity<JsonNode> getBuildInfo(String jobName, String buildNumber) {
        return restClient.get()
            .uri("/job/{job}/{build}/api/json", jobName, buildNumber)
            .retrieve()
            .toEntity(JsonNode.class);
    }


    public ResponseEntity<JsonNode> getBuildInfo(String jobName, String buildNumber, String queryParams) {
        return restClient.get()
            .uri("/job/{job}/{build}/api/json?tree={params}", jobName, buildNumber, queryParams)
            .retrieve()
            .toEntity(JsonNode.class);
    }


    public ResponseEntity<JsonNode> getbuildConsoleLog(String jobName, String buildNumber) {
        return restClient.get()
            .uri("/job/{job}/{build}/consoleText", jobName, buildNumber)
            .retrieve()
            .toEntity(JsonNode.class);
    }


    public ResponseEntity<JsonNode> getBuildHistory(String jobName, int limit) {
        limit = Math.max(1, Math.min(30, limit));
        String query = String.format("builds[number,url,id,result,timestamp,duration]{,%s}", limit);
        return getJobInfo(jobName, query);
    }


    public JsonNode getBuildParameters(String job) {
        JsonNode root = getJobInfo(job).getBody();
        for (var node: root.path("property")) {
            if (node.path("_class").asText().equals(FieldProperties.PARAMETERS_DEFINITION)) {
                return node.path("parameterDefinitions");
            }
        }
        return null;
    }

    // rebuild with last params or build with new params
    public ResponseEntity<Void> buildJob(String job, MultiValueMap<String, String> buildParams) {
        JsonNode root = getJobInfo(job, "property[parameterDefinitions[name]]").getBody();
        if (!isParameterDefinitionsPresent(root)) {
            var buildResponse = restClient.post()
                .uri("/job/{job}/build")
                .retrieve()
                .toBodilessEntity();
            
            logger.debug("[{}] build triggered.", job);
            return buildResponse;
        }
        var buildResponse = restClient.post()
            .uri("/job/{job}/buildWithParameters", job)
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(buildParams)
            .retrieve()
            .toBodilessEntity();
        
        logger.debug("[{}] build triggered with build parameters.", job);
        return buildResponse;
    }

    public ResponseEntity<Void> abortJob(String job) {
        
        JsonNode resp = getJobInfo(job, "number,building").getBody();
        int build=resp.path("number").asInt();
        var abortResponse = restClient.post()
            .uri("/job/{job}/{build}/stop", job, build)
            .retrieve()
            .toBodilessEntity();

        logger.debug("Job [{}] aborted.", job);
        return abortResponse;
    }

    public ResponseEntity<JsonNode> listAllQueued() {
        return restClient.get()
            .uri("/queue/api/json?tree=items[id,task[name,url],why,blocked,stuck,inQueueSince]")
            .retrieve()
            .toEntity(JsonNode.class);
    }

    public ResponseEntity<JsonNode> getQueuedItem(String queueId) {
        return restClient.get()
            .uri("/queue/item/{queueId}/api/json", queueId)
            .retrieve()
            .toEntity(JsonNode.class);
    }

    // 204 on success, 500 if not building
    public ResponseEntity<Void> cancelQueuedItem(String queueId) {
        // handle the check in service class if the build is running
        // JsonNode queuedItem = getQueuedItem(queueId).getBody();
        // if (queuedItem.get("executable") != null) {
        //     logger.debug("QueueId [{}] is building.", queueId);
        //     return false;
        // }
        return restClient.post()
            .uri("/queue/cancelItem?id={id}", queueId)
            .retrieve()
            .toBodilessEntity();
    }

    /*
    TODO: add global search query /search?q={}
    */

    private boolean isParameterDefinitionsPresent(JsonNode rootNode) {
        if (rootNode.isArray()) {
            for(JsonNode prop: rootNode.path("property")) {
                if (prop.has("parameterDefinitions"))
                    return true;
            }
        }
        return false;
    }
}
