package com.chemistryacademy.lms.repo;
import com.chemistryacademy.lms.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface EnrollmentRepository extends JpaRepository<Enrollment,Long> {
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);
    List<Enrollment> findByStudentEmail(String email);
    List<Enrollment> findByCourseId(Long courseId);
}
