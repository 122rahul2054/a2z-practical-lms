package com.chemistryacademy.lms.controller;

import com.chemistryacademy.lms.model.*;
import com.chemistryacademy.lms.repo.*;
import com.chemistryacademy.lms.service.LiveClassEmailService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class LiveClassController {
    private final LiveClassRepository liveClasses;
    private final EnrollmentRepository enrollments;
    private final UserRepository users;
    private final CourseRepository courses;
    private final LiveClassEmailService emailService;

    public LiveClassController(LiveClassRepository l, EnrollmentRepository e, UserRepository u,
                               CourseRepository c, LiveClassEmailService mail) {
        liveClasses=l; enrollments=e; users=u; courses=c; emailService=mail;
    }

    public record EnrollmentStudentView(Long studentId, String studentName, String studentEmail,
                                        String mobile, Long courseId, String board, String courseTitle) {}
    public record LiveClassRequest(@NotNull Long studentId, @NotNull Long courseId,
                                   @NotBlank @Size(max=120) String title,
                                   @NotBlank @Size(max=1000) String meetUrl,
                                   @NotNull LocalDateTime scheduledAt) {}
    public record LiveClassView(Long id, Long studentId, String studentName, String studentEmail,
                                Long courseId, String board, String courseTitle, String title,
                                String meetUrl, LocalDateTime scheduledAt, boolean emailSent) {}

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/enrollments")
    public List<EnrollmentStudentView> enrolledStudents() {
        return enrollments.findAll().stream().map(e -> new EnrollmentStudentView(
            e.getStudent().getId(), e.getStudent().getFullName(), e.getStudent().getEmail(),
            e.getStudent().getMobile(), e.getCourse().getId(), e.getCourse().getBoard().name(),
            e.getCourse().getTitle())).toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/live-classes")
    public List<LiveClassView> allLiveClasses() {
        return liveClasses.findAllByOrderByScheduledAtDesc().stream().map(this::view).toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/live-classes")
    public LiveClassView create(@Valid @RequestBody LiveClassRequest request) {
        AppUser student=users.findById(request.studentId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Student not found"));
        Course course=courses.findById(request.courseId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Course not found"));
        if(student.getRole()!=Role.STUDENT) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Select a student account");
        if(!enrollments.existsByStudentIdAndCourseId(student.getId(),course.getId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"This student is not enrolled in the selected course");
        if(request.scheduledAt().isBefore(LocalDateTime.now().minusMinutes(1)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Class date and time must be in the future");
        if(!request.meetUrl().matches("https://meet\\.google\\.com/[A-Za-z0-9-]+/?"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter a valid Google Meet URL, such as https://meet.google.com/abc-defg-hij");

        LiveClass liveClass=new LiveClass();
        liveClass.setStudent(student); liveClass.setCourse(course); liveClass.setTitle(request.title().trim());
        liveClass.setMeetUrl(request.meetUrl().trim()); liveClass.setScheduledAt(request.scheduledAt());
        liveClass=liveClasses.save(liveClass);
        try { emailService.send(liveClass); liveClass.setEmailSent(true); liveClass=liveClasses.save(liveClass); }
        catch (Exception ignored) { /* Keep the class in the dashboard; admin can retry email. */ }
        return view(liveClass);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/admin/live-classes/{id}/resend-email")
    public LiveClassView resendEmail(@PathVariable Long id) {
        LiveClass liveClass=liveClasses.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Live class not found"));
        try { emailService.send(liveClass); liveClass.setEmailSent(true); liveClass=liveClasses.save(liveClass); }
        catch (Exception ex) { throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Email could not be sent. Check SMTP settings in application.properties."); }
        return view(liveClass);
    }

    @GetMapping("/me/live-classes")
    public List<LiveClassView> myLiveClasses(Authentication auth) {
        return liveClasses.findByStudentEmailOrderByScheduledAtAsc(auth.getName()).stream().map(this::view).toList();
    }

    private LiveClassView view(LiveClass c) {
        return new LiveClassView(c.getId(),c.getStudent().getId(),c.getStudent().getFullName(),c.getStudent().getEmail(),
            c.getCourse().getId(),c.getCourse().getBoard().name(),c.getCourse().getTitle(),c.getTitle(),
            c.getMeetUrl(),c.getScheduledAt(),c.isEmailSent());
    }
}
