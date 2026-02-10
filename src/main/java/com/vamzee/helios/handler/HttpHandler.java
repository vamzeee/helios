package com.vamzee.helios.handler;

import com.vamzee.helios.model.TaskType;
import com.vamzee.helios.service.HttpService;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class HttpHandler implements TaskHandler{

    private final HttpService httpService;

    public HttpHandler(HttpService httpService) {
        this.httpService = httpService;
    }

    @Override
    public boolean isApplicable(TaskType taskType) {
        return TaskType.HTTP_REQUEST.equals(taskType);
    }

    @Override
    public Map<String, Object> execute(Map<String, Object> payload) {

        String httpMethod = String.valueOf(payload.get("method"));
        String url = String.valueOf(payload.get("url"));

        if (HttpMethod.GET.matches(httpMethod)) {
            String output = httpService.makeGetRequest(url);
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("payload", output);
            return response;
        }
        return Map.of();
    }
}
