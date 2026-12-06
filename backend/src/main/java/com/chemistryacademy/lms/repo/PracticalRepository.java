package com.chemistryacademy.lms.repo;
import com.chemistryacademy.lms.model.Practical;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface PracticalRepository extends JpaRepository<Practical,Long> {
    List<Practical> findByCourseIdAndPublishedTrueOrderByPracticalNumber(Long courseId);
    List<Practical> findByCourseIdOrderByPracticalNumber(Long courseId);
    Optional<Practical> findByIdAndCourseId(Long id, Long courseId);
}
