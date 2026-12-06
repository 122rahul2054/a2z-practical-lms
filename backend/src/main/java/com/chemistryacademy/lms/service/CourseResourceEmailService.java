package com.chemistryacademy.lms.service;

import com.chemistryacademy.lms.model.AppUser;
import com.chemistryacademy.lms.model.CourseResource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class CourseResourceEmailService {
    private final JavaMailSender mailSender;
    @Value("${spring.mail.username:}") private String from;

    public CourseResourceEmailService(JavaMailSender mailSender) { this.mailSender = mailSender; }

    public void send(CourseResource resource, AppUser student) {
        SimpleMailMessage message = new SimpleMailMessage();
        if (from != null && !from.isBlank()) message.setFrom(from);
        message.setTo(student.getEmail());
        message.setSubject("A2Z Practical - New " + resource.getLinkType() + " for " + resource.getCourse().getBoard());
        message.setText("Hello " + student.getFullName() + ",\n\n"
                + "A new learning resource has been shared for your purchased course.\n\n"
                + "Course: " + resource.getCourse().getTitle() + " (" + resource.getCourse().getBoard() + ")\n"
                + "Title: " + resource.getTitle() + "\n"
                + "Type: " + resource.getLinkType() + "\n"
                + (resource.getDescription() == null ? "" : "Details: " + resource.getDescription() + "\n")
                + "Open link: " + resource.getUrl() + "\n\nA2Z Practical");
        mailSender.send(message);
    }
}
