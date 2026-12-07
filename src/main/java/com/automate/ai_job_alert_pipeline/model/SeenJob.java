package com.automate.ai_job_alert_pipeline.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Id;

import java.time.Instant;

@Entity
@Table(name = "seen_jobs")
public class SeenJob {
    @Id
    @Column(name = "job_id", columnDefinition = "TEXT")
    private String jobId;

    @Column(nullable = false)
    private String title;

    private String company;

    private String location;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String url;

    @Column(name = "match_score")
    private Integer matchScore;

    @Column(name = "german_ok")
    private Boolean germanOk = false;

    @Column(name = "ai_reason", columnDefinition = "TEXT")
    private String aiReason;

    @Column(name = "alert_sent")
    private Boolean alertSent = false;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public SeenJob() {
    }

    public SeenJob(String jobId, String title, String company, String location, String url,
                   Integer matchScore, Boolean germanOk, String aiReason, Boolean alertSent) {
        this.jobId = jobId;
        this.title = title;
        this.company = company != null ? company : "";
        this.location = location;
        this.url = url;
        this.matchScore = matchScore;
        this.germanOk = germanOk;
        this.aiReason = aiReason;
        this.alertSent = alertSent;
        this.createdAt = Instant.now();
    }

    public String getJobId() {
        return jobId;
    }

    public String getTitle() {
        return title;
    }

    public String getCompany() {
        return company;
    }

    public String getLocation() {
        return location;
    }

    public String getUrl() {
        return url;
    }

    public Integer getMatchScore() {
        return matchScore;
    }

    public Boolean getGermanOk() {
        return germanOk;
    }

    public String getAiReason() {
        return aiReason;
    }

    public Boolean getAlertSent() {
        return alertSent;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
