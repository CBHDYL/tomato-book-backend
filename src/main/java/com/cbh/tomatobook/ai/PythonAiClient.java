package com.cbh.tomatobook.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class PythonAiClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public PythonAiClient(RestTemplate restTemplate,
                          @Value("${ai.service.base-url:http://localhost:9000}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public String postRecommendations(Map<String, Object> payloadJsonMap) {
        String url = baseUrl + "/recommendations";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(payloadJsonMap, headers);

        ResponseEntity<String> res = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
        return res.getBody();
    }
}
