package com.chemistryacademy.lms.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="payments")
public class Payment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false) private AppUser student;
    @ManyToOne(optional=false) private Course course;
    @Column(nullable=false, precision=10, scale=2) private BigDecimal amount;
    @Column(nullable=false, unique=true) private String transactionId;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private PaymentStatus status=PaymentStatus.PENDING;
    private String note;
    private LocalDateTime submittedAt=LocalDateTime.now();
    private LocalDateTime reviewedAt;

    public Payment() {}
    public Long getId(){return id;}
    public AppUser getStudent(){return student;}
    public void setStudent(AppUser v){student=v;}
    public Course getCourse(){return course;}
    public void setCourse(Course v){course=v;}
    public BigDecimal getAmount(){return amount;}
    public void setAmount(BigDecimal v){amount=v;}
    public String getTransactionId(){return transactionId;}
    public void setTransactionId(String v){transactionId=v;}
    public PaymentStatus getStatus(){return status;}
    public void setStatus(PaymentStatus v){status=v;}
    public String getNote(){return note;}
    public void setNote(String v){note=v;}
    public LocalDateTime getSubmittedAt(){return submittedAt;}
    public LocalDateTime getReviewedAt(){return reviewedAt;}
    public void setReviewedAt(LocalDateTime v){reviewedAt=v;}
}
