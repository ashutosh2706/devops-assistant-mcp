package ai.devops.assistant.jenkins;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.*;
import com.fasterxml.jackson.databind.JsonNode;
import ai.devops.assistant.jenkins.config.JenkinsConfig;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.function.Supplier;

@Component
public class JenkinsClient {
    
    private final RestClient restClient;
    private final String BASE_URL;
    private final Logger logger = LoggerFactory.getLogger(JenkinsClient.class);


    public JenkinsClient(JenkinsConfig jenkinsConfig) {
        this.BASE_URL = jenkinsConfig.url();
        this.restClient = RestClient.builder()
            .baseUrl(BASE_URL)
            .defaultHeaders(headers -> headers.setBasicAuth(
                jenkinsConfig.username(),
                jenkinsConfig.token()
            ))
            .build();
    }

    private <T> T execute(Supplier<T> supplier) {
        try {
            return supplier.get();
        } catch (HttpClientErrorException.NotFound e) {
            throw new RuntimeException("[404 NOT FOUND] Requested resource was not found.");
        } catch (HttpClientErrorException.Unauthorized e) {
            logger.error("401 Unauthorized.", e);
            throw new RuntimeException("[401 UNAUTHORIZED] Request unauthorized.");
        } catch (HttpClientErrorException.Forbidden e) {
            logger.error("403 Forbidden.", e);
            throw new RuntimeException("[403 FORBIDDEN] Insufficient user access or privilege");
        } catch (HttpServerErrorException.InternalServerError e) {
            logger.error("500 Internal Server Error.", e);
            throw new RuntimeException("[500 INTERNAL SERVER ERROR] An error Occurred");
        } catch (HttpServerErrorException.ServiceUnavailable e) {
            logger.error("503 Service Unavailable.", e);
            throw new RuntimeException("[503 SERVICE UNAVAILABLE] Jenkins service is unavailable.");
        } catch (ResourceAccessException e) {
            logger.error("Connection refused.", e);
            throw new RuntimeException("[ERROR: CONNECTION REFUSED]. Jenkins server refused connection.");
            // Connection refused, timeout, DNS, SSL
        } catch (HttpMessageConversionException e) {
            logger.error("Message Conversion Failed. Invalid response format.", e);
            throw new RuntimeException("Message Conversion Failed. Invalid response format");
        } catch (RestClientException e) {
            logger.error("RestClient Failure.", e);
            throw new RuntimeException("RestClient Failure");
        }
    }

    private JsonNode getRequest(String uri) {
        logger.debug("[getRequest] Uri: {}", uri);
        return execute(() -> restClient.get()
                .uri(uri)
                .retrieve()
                .body(JsonNode.class)
        );
    }


    private void postRequest(String uri, MultiValueMap<String, String> params) {
        logger.debug("[postRequest] Uri: {}", uri);
        if (params == null || params.isEmpty()) {
            execute(() -> restClient.post()
                    .uri(uri)
                    .retrieve()
                    .toBodilessEntity()
            );
        } else {
            execute(() -> restClient.post()
                    .uri(uri)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(params)
                    .retrieve()
                    .toBodilessEntity()
            );
        }
    }

    public JsonNode getAllJobs() {
        return getRequest("/api/json?tree=jobs[name,url]");
    }

    public JsonNode getJobInfo(String jobName) {
        return getRequest(String.format("/job/%s/api/json", jobName));
    }

    public JsonNode getJobInfo(String jobName, String queryParams) {
        return getRequest(String.format("/job/%s/api/json?tree=%s", jobName, queryParams));
    }

    public JsonNode getBuildInfo(String jobName, String buildNumber) {
        return getRequest(String.format("/job/%s/%s/api/json", jobName, buildNumber));
    }

    public JsonNode getBuildInfo(String jobName, String buildNumber, String queryParams) {
        return getRequest(String.format("/job/%s/%s/api/json?tree=%s", jobName, buildNumber, queryParams));
    }

    public String getBuildConsoleLog(String jobName, String buildNumber) {
        String uri = String.format("/job/%s/%s/consoleText", jobName, buildNumber);
        logger.debug("[getBuildConsoleLog] Uri: {}", uri);
        return execute(() -> restClient.get()
                .uri(uri)
                .retrieve()
                .body(String.class)
        );
    }

    public JsonNode getFolderContents(String folder) {
        return getRequest(String.format("/job/%s/api/json", folder));
    }

    public JsonNode getJobBuildHistory(String jobName, int limit) {
        limit = Math.max(1, Math.min(15, limit));
        String query = String.format("builds[number,url,id,result,timestamp,duration,inProgress,nextBuild[number],previousBuild[number]]{,%s}", limit);
        logger.debug("[getJobBuildHistory] Query: {}", query);
        URI uri = UriComponentsBuilder
                .fromUriString("/job/" + jobName + "/api/json")
                .queryParam("tree", query)
                .build(false)
                .toUri();
        return execute(() -> restClient.get()
                .uri(uri)
                .retrieve()
                .body(JsonNode.class)
        );
    }

    public String getJobConfigXML(String job) {
        getRequest(String.format("/job/%s/api/json", job));  // preflight check. this will throw if any exception occurs
        String uri = String.format("/job/%s/config.xml", job);
        logger.debug("[getJobConfigXML] Uri: {}", uri);
        return restClient.get()
                .uri(uri)
                .retrieve()
                .body(String.class);
    }

    public JsonNode getJobBuildParameters(String job) {
        JsonNode root = getJobInfo(job);
        for (var node: root.path("property")) {
            if (node.path("_class").asText().equals(FieldProperties.PARAMETERS_DEFINITION)) {
                return node.path("parameterDefinitions");
            }
        }
        return null;
    }

    public void buildJob(String job, MultiValueMap<String, String> buildParams) {
        JsonNode root = getJobInfo(job, "property[parameterDefinitions[name]]");
        if (!isParameterDefinitionsPresent(root)) {
            postRequest(String.format("/job/%s/build", job), null);
            logger.debug("[{}] build triggered.", job);
            return;
        }
        postRequest(String.format("/job/%s/buildWithParameters", job), buildParams);
        logger.debug("[{}] build triggered with parameters.", job);
    }

    public void abortJob(String job) {
        JsonNode resp = getJobInfo(job, "number,building");
        int build=resp.path("number").asInt();
        postRequest(String.format("/job/%s/%s/stop", job, build), null);
        logger.debug("Job [{}] aborted.", job);
    }

    public void disableJob(String job) {
        postRequest(String.format("/job/%s/disable", job), null);
        logger.debug("Job [{}] disabled.", job);
    }

    public void enableJob(String job) {
        postRequest(String.format("/job/%s/enable", job), null);
        logger.debug("Job [{}] enabled.", job);
    }

    public JsonNode listAllQueued() {
        return getRequest("/queue/api/json?tree=items[id,task[name,url],why,blocked,stuck,inQueueSince]");
    }

    public JsonNode getQueuedItem(Integer queueId) {
        return getRequest(String.format("/queue/item/%s/api/json?tree=executable", queueId));
    }

    // 204 on success, 500 if not building
    public void cancelQueuedItem(Integer queueId) {
        postRequest(String.format("/queue/cancelItem?id=%s", queueId), null);
    }

    public JsonNode listAllAgents() {
        String uri = "/computer/api/json?tree=computer[displayName,assignedLabels[name],description,offline,idle,numExecutors,offlineCauseReason]";
        return getRequest(uri);
    }

    public JsonNode agentInfo(String agent) {
        String tree = "displayName,assignedLabels[name],description,offline,idle,numExecutors,offlineCauseReason,executors[currentExecutable[fullDisplayName,url]],monitorData[*]";
        String uri = String.format("/computer/%s/api/json?tree=%s", agent, tree);
        return getRequest(uri);
    }

    public JsonNode getPipelineStages(String job, Integer buildNumber) {
        return getRequest(String.format("job/%s/%s/wfapi/describe", job, buildNumber));
    }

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
