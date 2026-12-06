package com.chemistryacademy.lms.repo;
import com.chemistryacademy.lms.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CourseRepository extends JpaRepository<Course,Long> {
    Optional<Course> findByBoard(Board board);
}
