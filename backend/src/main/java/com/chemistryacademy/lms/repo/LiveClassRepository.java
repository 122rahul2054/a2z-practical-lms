package com.chemistryacademy.lms.repo;

import com.chemistryacademy.lms.model.LiveClass;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LiveClassRepository extends JpaRepository<LiveClass, Long> {
    List<LiveClass> findByStudentEmailOrderByScheduledAtAsc(String email);
    List<LiveClass> findAllByOrderByScheduledAtDesc();
}
