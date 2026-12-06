package com.chemistryacademy.lms.controller;

import com.chemistryacademy.lms.model.*;
import com.chemistryacademy.lms.repo.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;

@RestController
@RequestMapping("/api")
public class CourseController {
    private final CourseRepository courses; private final PracticalRepository practicals;
    private final EnrollmentRepository enrollments; private final UserRepository users;
    public CourseController(CourseRepository c, PracticalRepository p, EnrollmentRepository e, UserRepository u){courses=c;practicals=p;enrollments=e;users=u;}

    public record CourseView(Long id, String board, String title, java.math.BigDecimal price, long practicalCount) {}
    public record PracticalView(Long id, Integer practicalNumber, String title, String topic, String aim, String procedureText, String observations, String result, String precautions) {}

    @GetMapping("/courses") public List<CourseView> allCourses(){
        return courses.findAll().stream().filter(Course::isActive).map(c->new CourseView(c.getId(),c.getBoard().name(),c.getTitle(),c.getPrice(),149)).toList();
    }
    @GetMapping("/courses/{courseId}/practicals")
    public List<PracticalView> coursePracticals(@PathVariable Long courseId, Authentication auth) {
        Course course=courses.findById(courseId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Course not found"));
        boolean allowed=auth!=null && users.findByEmail(auth.getName()).map(u->u.getRole()==Role.ADMIN || enrollments.existsByStudentIdAndCourseId(u.getId(),courseId)).orElse(false);
        List<Practical> list=allowed?practicals.findByCourseIdOrderByPracticalNumber(courseId):practicals.findByCourseIdAndPublishedTrueOrderByPracticalNumber(courseId);
        return list.stream().map(p->new PracticalView(p.getId(),p.getPracticalNumber(),p.getTitle(),p.getTopic(),
            allowed?p.getAim():null,allowed?p.getProcedureText():null,allowed?p.getObservations():null,allowed?p.getResult():null,allowed?p.getPrecautions():null)).toList();
    }
    @GetMapping("/me")
    public Map<String,Object> me(Authentication auth) {
        AppUser u=users.findByEmail(auth.getName()).orElseThrow();
        Map<String,Object> profile = new HashMap<>();
        profile.put("id",u.getId());
        profile.put("fullName",u.getFullName());
        profile.put("email",u.getEmail());
        profile.put("mobile",u.getMobile());
        profile.put("role",u.getRole().name());
        return profile;
    }
    @GetMapping("/me/enrollments")
    public List<CourseView> myCourses(Authentication auth) {
        AppUser u=users.findByEmail(auth.getName()).orElseThrow();
        return enrollments.findByStudentEmail(u.getEmail()).stream().map(e->e.getCourse())
            .map(c->new CourseView(c.getId(),c.getBoard().name(),c.getTitle(),c.getPrice(),149)).toList();
    }
}
