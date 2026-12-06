package com.chemistryacademy.lms.controller;

import com.chemistryacademy.lms.model.*;
import com.chemistryacademy.lms.repo.*;
import com.chemistryacademy.lms.service.CourseResourceEmailService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CourseResourceController {
    private final CourseResourceRepository resources;
    private final CourseRepository courses;
    private final EnrollmentRepository enrollments;
    private final UserRepository users;
    private final CourseResourceEmailService emailService;

    public CourseResourceController(CourseResourceRepository resources, CourseRepository courses,
            EnrollmentRepository enrollments, UserRepository users, CourseResourceEmailService emailService) {
        this.resources = resources;
        this.courses = courses;
        this.enrollments = enrollments;
        this.users = users;
        this.emailService = emailService;
    }

    public record ResourceRequest(@NotNull Long courseId, @NotBlank @Size(max=150) String title,
            @NotBlank @Size(max=30) String linkType, @NotBlank @Size(max=2000) String url,
            @Size(max=1000) String description) {}

    public record ResourceView(Long id, Long courseId, String board, String courseTitle,
            String title, String linkType, String url, String description, java.time.LocalDateTime createdAt) {}

    public record ShareResult(ResourceView resource, int recipients, int emailsSent, int emailFailures) {}

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/course-resources")
    public List<ResourceView> allResources() {
        return resources.findAllByOrderByCreatedAtDesc().stream().map(this::view).toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/course-resources")
    public ShareResult createAndShare(@Valid @RequestBody ResourceRequest request) {
        Course course = courses.findById(request.courseId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
        String url = request.url().trim();
        try {
            URI parsed = URI.create(url);
            if (parsed.getScheme() == null || !(parsed.getScheme().equalsIgnoreCase("http")
                    || parsed.getScheme().equalsIgnoreCase("https")) || parsed.getHost() == null) {
                throw new IllegalArgumentException();
            }
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid http or https link");
        }

        CourseResource resource = new CourseResource();
        resource.setCourse(course);
        resource.setTitle(request.title().trim());
        resource.setLinkType(request.linkType().trim());
        resource.setUrl(url);
        resource.setDescription(request.description() == null ? null : request.description().trim());
        resource = resources.save(resource);

        List<Enrollment> enrolled = enrollments.findByCourseId(course.getId());
        int sent = 0;
        int failures = 0;
        for (Enrollment enrollment : enrolled) {
            try {
                emailService.send(resource, enrollment.getStudent());
                sent++;
            } catch (Exception ex) {
                failures++;
            }
        }
        return new ShareResult(view(resource), enrolled.size(), sent, failures);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/admin/course-resources/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        if (!resources.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");
        resources.deleteById(id);
    }

    @GetMapping("/me/course-resources")
    public List<ResourceView> myResources(Authentication authentication) {
        AppUser student = users.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Student not found"));
        if (student.getRole() != Role.STUDENT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Student account required");
        }
        List<Long> courseIds = enrollments.findByStudentEmail(student.getEmail()).stream()
                .map(e -> e.getCourse().getId()).distinct().toList();
        if (courseIds.isEmpty()) return List.of();
        return resources.findByCourseIdInOrderByCreatedAtDesc(courseIds).stream().map(this::view).toList();
    }

    private ResourceView view(CourseResource resource) {
        return new ResourceView(resource.getId(), resource.getCourse().getId(),
                resource.getCourse().getBoard().name(), resource.getCourse().getTitle(),
                resource.getTitle(), resource.getLinkType(), resource.getUrl(),
                resource.getDescription(), resource.getCreatedAt());
    }
}
