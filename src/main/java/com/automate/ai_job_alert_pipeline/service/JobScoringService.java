package com.automate.ai_job_alert_pipeline.service;

import com.automate.ai_job_alert_pipeline.dto.JSearchResponse;
import com.automate.ai_job_alert_pipeline.dto.JobMatchResult;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class JobScoringService {
    private static final String SYSTEM_PROMPT = """
            You are a technical recruiter evaluating a job posting for a candidate in Germany.

            Candidate Profile:
            - Experience: 4+ years as a Backend / Full-Stack Software Engineer.
            - Core Stack: Java (8, 11, 17), Spring Boot, Micronaut, RESTful APIs, Apache Kafka, Debezium.
            - Databases & Cloud: MySQL, Oracle, Cassandra, MongoDB, Docker, Kubernetes, OpenShift, GCP, Terraform, Helm, CI/CD (GitHub Actions, Jenkins).
            - Frontend (Secondary): Angular, TypeScript, Next.js.
            - Location: Amberg, Germany (open to relocation anywhere in Germany, hybrid, or remote).
            - Work Authorization: Valid German work permit (no visa sponsorship needed).
            - Languages: English (C1/C2), German (B2 certified Beruf).

            Rules:
            1. Reject (matchScore < 50, germanRequirementOk = false) if the role strictly requires C1/native German.
            2. Reject (matchScore < 50) if the primary backend language is C#/.NET, PHP, or Ruby with no Java.
            3. Prioritize roles using Java, Spring Boot, Microservices, Kafka, Kubernetes, or Cloud.
            4. Keep 'reason' to 2 concise sentences.
            """;

    private final ChatClient chatClient;

    public JobScoringService(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .build();
    }
    public JobMatchResult evaluate(JSearchResponse.JobItem job) {
        String jobDescription = job.description() != null && job.description().length() > 4000
                ? job.description().substring(0, 4000)
                : String.valueOf(job.description());

        return chatClient.prompt()
                .user(u -> u.text("""
                        Evaluate this job posting:
                        Title: {title}
                        Company: {company}
                        Location: {location}
                        Description:
                        {description}
                        """).param("title", job.title())
                        .param("company", job.company())
                        .param("location", job.formattedLocation())
                        .param("description", jobDescription))
                .call()
                .entity(JobMatchResult.class);

    }
}
