
package com.chemistryacademy.lms.service;

import com.chemistryacademy.lms.model.LiveClass;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

@Service
public class LiveClassEmailService {

    private final RestClient restClient;

    @Value("${resend.api.key:}")
    private String resendApiKey;

    @Value("${resend.from:onboarding@resend.dev}")
    private String fromEmail;

    public LiveClassEmailService(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public void send(LiveClass liveClass) {

        if (resendApiKey == null || resendApiKey.isBlank()) {
            throw new IllegalStateException("Resend API key is missing.");
        }

        String emailText =
                "Hello " + liveClass.getStudent().getFullName() + ",\n\n"
                        + "Your individual Chemistry practical live class has been scheduled.\n\n"
                        + "Course: " + liveClass.getCourse().getTitle()
                        + " (" + liveClass.getCourse().getBoard() + ")\n"
                        + "Class: " + liveClass.getTitle() + "\n"
                        + "Date and time: " + liveClass.getScheduledAt() + "\n"
                        + "Google Meet link: " + liveClass.getMeetUrl() + "\n\n"
                        + "This link is assigned to you. Please do not share it.\n\n"
                        + "A2Z Practical";

        Map<String, Object> requestBody = Map.of(
                "from", fromEmail,
                "to", List.of(liveClass.getStudent().getEmail()),
                "subject", "A2Z Practical - Your individual Google Meet class link",
                "text", emailText
        );

        try {
            restClient.post()
                    .uri("https://api.resend.com/emails")
                    .header("Authorization", "Bearer " + resendApiKey)
                    .header("Content-Type", "application/json")
                    .body(requestBody)
                    .retrieve()
                    .toBodilessEntity();

        } catch (RestClientException ex) {
            throw new IllegalStateException(
                    "Failed to send live class email through Resend.", ex);
        }
    }
}
