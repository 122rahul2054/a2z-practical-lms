
package com.chemistryacademy.lms.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final RestClient restClient;

    @Value("${app.support.email:${app.admin.email:admin@chemistryacademy.local}}")
    private String supportEmail;

    @Value("${resend.api.key:}")
    private String resendApiKey;

    @Value("${resend.from:onboarding@resend.dev}")
    private String fromEmail;

    public SupportController(RestClient.Builder builder) {
        this.restClient = builder.build();
    }

    public record SupportQueryRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 7, max = 20) String mobile,
            @NotBlank @Size(max = 1500) String query
    ) {}

    @PostMapping("/query")
    public Map<String, String> submitQuery(
            @Valid @RequestBody SupportQueryRequest request) {

        if (resendApiKey == null || resendApiKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Email service is not configured."
            );
        }

        String emailText =
                "A student has submitted a support request through the A2Z Practical chatbot.\n\n"
                        + "Student name: " + request.name() + "\n"
                        + "Student email: " + request.email() + "\n"
                        + "Student phone: " + request.mobile() + "\n\n"
                        + "Issue / question:\n" + request.query() + "\n";

        Map<String, Object> requestBody = Map.of(
                "from", fromEmail,
                "to", List.of(supportEmail),
                "reply_to", request.email(),
                "subject", "A2Z Practical support request - " + request.name(),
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
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "We could not send your support request right now. Please try again later or contact the academy directly."
            );
        }

        return Map.of(
                "message",
                "Your support request has been sent to A2Z Practical."
        );
    }
}
