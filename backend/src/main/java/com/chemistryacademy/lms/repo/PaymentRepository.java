package com.chemistryacademy.lms.repo;
import com.chemistryacademy.lms.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PaymentRepository extends JpaRepository<Payment,Long> {
    List<Payment> findByStudentEmailOrderBySubmittedAtDesc(String email);
    List<Payment> findByStatusOrderBySubmittedAtAsc(PaymentStatus status);
}
