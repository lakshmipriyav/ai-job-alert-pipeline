package com.automate.ai_job_alert_pipeline.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record JSearchResponse(String status, DataWrapper data) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DataWrapper(List<JobItem> jobs) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record JobItem(
            @JsonProperty("job_id") String jobId,
            @JsonProperty("job_title") String title,
            @JsonProperty("employer_name") String company,
            @JsonProperty("job_city") String city,
            @JsonProperty("job_country") String country,
            @JsonProperty("job_apply_link") String applyUrl,
            @JsonProperty("job_description") String description) {
        public String formattedLocation() {
            if (city != null && !city.isBlank() ) {
                return city + (country != null ? ", " + country : "");
            } return country != null ? country: "Germany";
        }
    }
}
