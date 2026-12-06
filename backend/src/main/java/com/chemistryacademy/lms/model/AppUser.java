package com.chemistryacademy.lms.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class AppUser {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String fullName;
    @Column(nullable = false, unique = true) private String email;
    private String mobile;
    @Column(nullable = false) private String password;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Role role = Role.STUDENT;
    @Column(nullable = true)
    private Boolean emailVerified = false;
    private String emailOtpHash;
    private LocalDateTime emailOtpExpiresAt;
    private LocalDateTime emailOtpLastSentAt;
    private Integer emailOtpAttempts = 0;
    private LocalDateTime createdAt = LocalDateTime.now();
    public AppUser() {}
    public Long getId(){return id;}
    public String getFullName(){return fullName;}
    public void setFullName(String v){fullName=v;}
    public String getEmail(){return email;}
    public void setEmail(String v){email=v;}
    public String getMobile(){return mobile;}
    public void setMobile(String v){mobile=v;}
    public String getPassword(){return password;}
    public void setPassword(String v){password=v;}
    public Role getRole(){return role;}
    public void setRole(Role v){role=v;}
    public boolean isEmailVerified(){return Boolean.TRUE.equals(emailVerified);}
    public void setEmailVerified(boolean v){emailVerified=v;}
    public String getEmailOtpHash(){return emailOtpHash;}
    public void setEmailOtpHash(String v){emailOtpHash=v;}
    public LocalDateTime getEmailOtpExpiresAt(){return emailOtpExpiresAt;}
    public void setEmailOtpExpiresAt(LocalDateTime v){emailOtpExpiresAt=v;}
    public LocalDateTime getEmailOtpLastSentAt(){return emailOtpLastSentAt;}
    public void setEmailOtpLastSentAt(LocalDateTime v){emailOtpLastSentAt=v;}
    public Integer getEmailOtpAttempts(){return emailOtpAttempts==null?0:emailOtpAttempts;}
    public void setEmailOtpAttempts(Integer v){emailOtpAttempts=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
