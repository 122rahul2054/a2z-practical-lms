
package com.chemistryacademy.lms.service;

import com.chemistryacademy.lms.model.AppUser;
import com.chemistryacademy.lms.model.CourseResource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;

@Service
public class CourseResourceEmailService {

    private final RestClient restClient;

    @Value("${resend.api.key:}")
    private String resendApiKey;

    @Value("${resend.from:onboarding@resend.dev}")
    private String fromEmail;

    public CourseResourceEmailService(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public void send(CourseResource resource, AppUser student) {

        if (resendApiKey == null || resendApiKey.isBlank()) {
            throw new IllegalStateException("Resend API key is missing.");
        }

        String subject = "A2Z Practical - New "
                + resource.getLinkType()
                + " for "
                + resource.getCourse().getBoard();

        String emailText =
                "Hello " + student.getFullName() + ",\n\n"
                        + "A new learning resource has been shared for your purchased course.\n\n"
                        + "Course: " + resource.getCourse().getTitle()
                        + " (" + resource.getCourse().getBoard() + ")\n"
                        + "Title: " + resource.getTitle() + "\n"
                        + "Type: " + resource.getLinkType() + "\n"
                        + (resource.getDescription() == null
                        ? ""
                        : "Details: " + resource.getDescription() + "\n")
                        + "Open link: " + resource.getUrl()
                        + "\n\nA2Z Practical";

        Map<String, Object> requestBody = Map.of(
                "from", fromEmail,
                "to", List.of(student.getEmail()),
                "subject", subject,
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
                    "Failed to send course resource email through Resend.", ex);
        }
    }
}
