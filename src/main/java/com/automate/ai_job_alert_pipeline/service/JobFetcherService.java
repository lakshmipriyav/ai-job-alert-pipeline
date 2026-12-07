package com.automate.ai_job_alert_pipeline.service;

import com.automate.ai_job_alert_pipeline.dto.JSearchResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import java.net.http.HttpClient;
import java.time.Duration;

import java.util.Collections;
import java.util.List;

@Service
public class JobFetcherService {
    private final RestClient restClient;
    private final String query;
    private final String country;
    private final String datePosted;
    private final int numPages;

    public JobFetcherService(@Value("${app.jsearch.base-url}") String baseUrl,
                             @Value("${app.jsearch.api-key}") String apiKey,
                             @Value("${app.jsearch.api-host}") String apiHost,
                             @Value("${app.jsearch.query}") String query,
                             @Value("${app.jsearch.country}") String country,
                             @Value("${app.jsearch.date-posted}") String datePosted,
                             @Value("${app.jsearch.num-pages}") int numPages) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15)).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(60));
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("X-RapidAPI-Key", apiKey)
                .defaultHeader("X-RapidAPI-Host", apiHost)
                .build();
        this.query = query;
        this.country = country;
        this.datePosted = datePosted;
        this.numPages = numPages;
    }
    public List<JSearchResponse.JobItem> fetchRecentJobs() {
        JSearchResponse response = restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/search-v2")
                        .queryParam("query", query)
                        .queryParam("country", country)
                        .queryParam("date_posted", datePosted)
                        .queryParam("num_pages", numPages)
                        .build())
                .retrieve()
                .body(JSearchResponse.class);

        if(response == null || response.data() == null) {
            System.out.println("No jobs found for the given criteria.");
            return Collections.emptyList();
        }
        return response.data().jobs();
    }
}
