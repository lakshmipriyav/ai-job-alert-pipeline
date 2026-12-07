package com.automate.ai_job_alert_pipeline.runner;

import com.automate.ai_job_alert_pipeline.dto.JSearchResponse;
import com.automate.ai_job_alert_pipeline.dto.JobMatchResult;
import com.automate.ai_job_alert_pipeline.model.SeenJob;
import com.automate.ai_job_alert_pipeline.repository.SeenJobRepository;
import com.automate.ai_job_alert_pipeline.service.JobFetcherService;
import com.automate.ai_job_alert_pipeline.service.JobScoringService;
import com.automate.ai_job_alert_pipeline.service.TelegramAlertService;
import org.springframework.beans.factory.annotation.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class JobAlertRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(JobAlertRunner.class);

    private final JobFetcherService jobFetcherService;
    private final JobScoringService jobScoringService;
    private final TelegramAlertService telegramAlertService;
    private final SeenJobRepository repository;
    private final int minMatchScore; // Minimum score threshold for job alerts

    public JobAlertRunner(JobFetcherService jobFetcherService,
                          JobScoringService jobScoringService,
                          TelegramAlertService telegramAlertService,
                          SeenJobRepository repository,
                          @Value("${app.jsearch.scoring.min-match-score:75}") int minMatchScore) {
        this.jobFetcherService = jobFetcherService;
        this.jobScoringService = jobScoringService;
        this.telegramAlertService = telegramAlertService;
        this.repository = repository;
        this.minMatchScore = minMatchScore;
    }
    @Override
    public void run(String... args) throws Exception {
        log.info("Starting AI job alert pipeline...");
        List<JSearchResponse.JobItem> jobs = jobFetcherService.fetchRecentJobs();
        log.info("Fetched {} jobs from JSearch.", jobs.size());

        int alertSent = 0;
        for(JSearchResponse.JobItem job : jobs) {
            if (job.jobId() == null || job.title() == null) {
                log.info("Skipping job with ID {} as it has already been seen.", job.jobId());
                continue; // Skip already seen jobs
            }
            String company = job.company() != null ? job.company() : "";
            boolean alreadySeen = repository.existsById(job.jobId())
                    || repository.existsByTitleIgnoreCaseAndCompanyIgnoreCase(job.title(), company);

            if (alreadySeen) {
                log.info("Skipping duplicate job: {} @ {}", job.title(), company);
                continue; // Skip already seen jobs
            }
            try {
                JobMatchResult result = jobScoringService.evaluate(job);
                boolean shouldAlert = result.matchScore() >= minMatchScore && result.germanOk();

                if( shouldAlert) {
                    telegramAlertService.sendJobAlert(job, result);
                    alertSent++;
                }
                repository.save(new SeenJob(
                        job.jobId(),
                        job.title(),
                        job.company(),
                        job.formattedLocation(),
                        job.applyUrl() != null ? job.applyUrl() : "",
                        result.matchScore(),
                        result.germanOk(),
                        result.reason(),
                        shouldAlert
                )); // Mark the job as seen
                log.info("Processed [{}] {} @ {} -> score={} (alerted={})",
                        job.jobId(), job.title(), job.company(), result.matchScore(), shouldAlert);
            } catch (Exception e) {
                log.error("Failed to process job {} ({}): {}", job.jobId(), job.title(), e.getMessage());
            }
        }
        // Add your job alert logic here
        log.info("Pipeline finished. Total alerts sent: {}", alertSent);
    }
}
