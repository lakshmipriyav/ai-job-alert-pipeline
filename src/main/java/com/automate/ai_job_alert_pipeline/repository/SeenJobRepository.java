package com.automate.ai_job_alert_pipeline.repository;

import com.automate.ai_job_alert_pipeline.model.SeenJob;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeenJobRepository extends JpaRepository<SeenJob, String> {
    boolean existsByTitleIgnoreCaseAndCompanyIgnoreCase(String title, String company);
}
