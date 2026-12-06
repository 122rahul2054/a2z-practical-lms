package com.chemistryacademy.lms.controller;

import com.chemistryacademy.lms.dto.PaymentDtos.*;
import com.chemistryacademy.lms.model.*;
import com.chemistryacademy.lms.repo.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PaymentController {
    private final PaymentRepository payments; private final CourseRepository courses;
    private final UserRepository users; private final EnrollmentRepository enrollments;
    public PaymentController(PaymentRepository p,CourseRepository c,UserRepository u,EnrollmentRepository e){payments=p;courses=c;users=u;enrollments=e;}

    public record PaymentView(Long id,String studentName,String studentEmail,String board,java.math.BigDecimal amount,String transactionId,String status,LocalDateTime submittedAt,String note) {}
    @PostMapping("/payments")
    public PaymentView submit(@Valid @RequestBody SubmitRequest req, Authentication auth) {
        AppUser student=users.findByEmail(auth.getName()).orElseThrow();
        Course course=courses.findById(req.courseId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Course not found"));
        if(!course.isActive()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Course is inactive");
        if(req.amount().compareTo(course.getPrice())!=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Submitted amount does not match course price");
        if(payments.existsById(-1L)) {} // no-op; transaction ID uniqueness is enforced by database
        Payment p=new Payment(); p.setStudent(student); p.setCourse(course); p.setAmount(req.amount());
        p.setTransactionId(req.transactionId().trim()); p.setNote(req.note());
        try { p=payments.save(p); } catch(Exception ex) { throw new ResponseStatusException(HttpStatus.CONFLICT,"Transaction ID may already be submitted"); }
        return view(p);
    }
    @GetMapping("/payments/mine")
    public List<PaymentView> mine(Authentication auth) {
        return payments.findByStudentEmailOrderBySubmittedAtDesc(auth.getName()).stream().map(this::view).toList();
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/payments")
    public List<PaymentView> pending() {
        return payments.findByStatusOrderBySubmittedAtAsc(PaymentStatus.PENDING).stream().map(this::view).toList();
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/admin/payments/{id}/review")
    public PaymentView review(@PathVariable Long id,@Valid @RequestBody ReviewRequest req) {
        Payment p=payments.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Payment not found"));
        if(p.getStatus()!=PaymentStatus.PENDING) throw new ResponseStatusException(HttpStatus.CONFLICT,"Payment already reviewed");
        p.setStatus(req.approve()?PaymentStatus.APPROVED:PaymentStatus.REJECTED);
        p.setReviewedAt(LocalDateTime.now()); p.setNote(req.note());
        p=payments.save(p);
        if(req.approve() && !enrollments.existsByStudentIdAndCourseId(p.getStudent().getId(),p.getCourse().getId()))
            enrollments.save(new Enrollment(p.getStudent(),p.getCourse()));
        return view(p);
    }
    private PaymentView view(Payment p){return new PaymentView(p.getId(),p.getStudent().getFullName(),p.getStudent().getEmail(),p.getCourse().getBoard().name(),p.getAmount(),p.getTransactionId(),p.getStatus().name(),p.getSubmittedAt(),p.getNote());}
}
