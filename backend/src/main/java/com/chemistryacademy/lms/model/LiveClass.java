package com.chemistryacademy.lms.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "live_classes")
public class LiveClass {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "student_id")
    private AppUser student;
    @ManyToOne(optional = false) @JoinColumn(name = "course_id")
    private Course course;
    @Column(nullable = false) private String title;
    @Column(nullable = false, length = 1000) private String meetUrl;
    @Column(nullable = false) private LocalDateTime scheduledAt;
    @Column(nullable = false) private boolean emailSent = false;
    @Column(nullable = false) private LocalDateTime createdAt = LocalDateTime.now();

    public LiveClass() {}
    public Long getId(){return id;}
    public AppUser getStudent(){return student;}
    public void setStudent(AppUser v){student=v;}
    public Course getCourse(){return course;}
    public void setCourse(Course v){course=v;}
    public String getTitle(){return title;}
    public void setTitle(String v){title=v;}
    public String getMeetUrl(){return meetUrl;}
    public void setMeetUrl(String v){meetUrl=v;}
    public LocalDateTime getScheduledAt(){return scheduledAt;}
    public void setScheduledAt(LocalDateTime v){scheduledAt=v;}
    public boolean isEmailSent(){return emailSent;}
    public void setEmailSent(boolean v){emailSent=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
