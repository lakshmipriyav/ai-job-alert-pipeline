package com.automate.ai_job_alert_pipeline.dto;

import java.util.List;

public record JobMatchResult(
        int matchScore,
        boolean germanOk,
        String reason,
        List<String> missingSkills
) {
}
