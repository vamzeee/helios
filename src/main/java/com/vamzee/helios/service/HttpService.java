package com.vamzee.helios.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class HttpService {

    private final WebClient webClient;

    public HttpService() {
        this.webClient = WebClient.builder().build();
    }

    public String makeGetRequest(String uri) {
        return webClient.get()
                        .uri(uri)
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();
    }
}
