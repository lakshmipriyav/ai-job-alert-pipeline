package com.automate.ai_job_alert_pipeline.service;

import com.automate.ai_job_alert_pipeline.dto.JSearchResponse;
import com.automate.ai_job_alert_pipeline.dto.JobMatchResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class TelegramAlertService {
    private final RestClient restClient;
    private final String botToken;
    private final String chatId;

    public TelegramAlertService(
            @Value("${app.telegram.bot-token}") String botToken,
            @Value("${app.telegram.chat-id}")String chatId) {
        this.restClient = RestClient.create("https://api.telegram.org");
        this.botToken = botToken;
        this.chatId = chatId;
    }

    public void sendJobAlert(JSearchResponse.JobItem job, JobMatchResult result) {
        String message = """
                🚀 New Job Match (%d/100)
                
                Role: %s
                Company: %s
                Location: %s
                
                Why it fits:
                %s
                
                Apply: %s
                """.formatted(
                result.matchScore(),
                job.title(),
                job.company(),
                job.formattedLocation(),
               result.reason(),
                job.applyUrl()
        );

        restClient.post()
                .uri("/bot%s/sendMessage".formatted(botToken))
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "chat_id", chatId,
                        "text", message,
                        "disable_web_page_preview", true
                ))
                .retrieve().toBodilessEntity();
    }

}
