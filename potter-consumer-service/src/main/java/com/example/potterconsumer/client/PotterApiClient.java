package com.example.potterconsumer.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.List;

/** Client for the third-party https://potterapi-fedeperin.vercel.app API (spells endpoint). */
@Component
public class PotterApiClient {

    private final RestClient restClient;

    public PotterApiClient(@Value("${potter.api.base-url}") String baseUrl) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .defaultHeader("Accept", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    /** Spells whose name matches the search text (potterapi returns "best matches"). */
    public List<SpellResponse> searchSpells(String name) {
        return fetch("spell '" + name + "'",
                () -> restClient.get().uri("/en/spells?search={name}", name));
    }

    public List<SpellResponse> getAllSpells() {
        return fetch("spell '<all>'", () -> restClient.get().uri("/en/spells"));
    }

    private List<SpellResponse> fetch(String description, java.util.function.Supplier<RestClient.RequestHeadersSpec<?>> request) {
        try {
            return request.get().retrieve()
                    .body(new ParameterizedTypeReference<List<SpellResponse>>() {});
        } catch (RestClientException e) {
            throw new PotterApiException("Failed to call potterapi for " + description + ": " + e.getMessage(), e);
        }
    }
}
