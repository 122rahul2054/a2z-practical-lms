package com.chemistryacademy.lms.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final JavaMailSender mailSender;

    @Value("${app.support.email:${app.admin.email:admin@chemistryacademy.local}}")
    private String supportEmail;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    public SupportController(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public record SupportQueryRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 7, max = 20) String mobile,
            @NotBlank @Size(max = 1500) String query
    ) {}

    @PostMapping("/query")
    public Map<String, String> submitQuery(@Valid @RequestBody SupportQueryRequest request) {
        SimpleMailMessage message = new SimpleMailMessage();
        if (fromEmail != null && !fromEmail.isBlank()) {
            message.setFrom(fromEmail);
        }
        message.setTo(supportEmail);
        message.setReplyTo(request.email());
        message.setSubject("A2Z Practical support request - " + request.name());
        message.setText(
                "A student has submitted a support request through the A2Z Practical chatbot.\n\n" +
                "Student name: " + request.name() + "\n" +
                "Student email: " + request.email() + "\n" +
                "Student phone: " + request.mobile() + "\n\n" +
                "Issue / question:\n" + request.query() + "\n"
        );

        try {
            mailSender.send(message);
        } catch (MailException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "We could not send your support request right now. Please try again later or contact the academy directly."
            );
        }

        return Map.of("message", "Your support request has been sent to A2Z Practical.");
    }
}
