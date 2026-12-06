package com.chemistryacademy.lms.service;

import com.chemistryacademy.lms.model.LiveClass;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class LiveClassEmailService {
    private final JavaMailSender mailSender;
    @Value("${spring.mail.username:}") private String from;
    public LiveClassEmailService(JavaMailSender mailSender){this.mailSender=mailSender;}

    public void send(LiveClass liveClass) {
        SimpleMailMessage message = new SimpleMailMessage();
        if (from != null && !from.isBlank()) message.setFrom(from);
        message.setTo(liveClass.getStudent().getEmail());
        message.setSubject("A2Z Practical - Your individual Google Meet class link");
        message.setText("Hello " + liveClass.getStudent().getFullName() + ",\n\n"
            + "Your individual Chemistry practical live class has been scheduled.\n\n"
            + "Course: " + liveClass.getCourse().getTitle() + " (" + liveClass.getCourse().getBoard() + ")\n"
            + "Class: " + liveClass.getTitle() + "\n"
            + "Date and time: " + liveClass.getScheduledAt() + "\n"
            + "Google Meet link: " + liveClass.getMeetUrl() + "\n\n"
            + "This link is assigned to you. Please do not share it.\n\nA2Z Practical");
        mailSender.send(message);
    }
}
