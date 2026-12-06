package com.chemistryacademy.lms.repo;

import com.chemistryacademy.lms.model.CourseResource;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CourseResourceRepository extends JpaRepository<CourseResource, Long> {
    List<CourseResource> findByCourseIdInOrderByCreatedAtDesc(List<Long> courseIds);
    List<CourseResource> findAllByOrderByCreatedAtDesc();
}
