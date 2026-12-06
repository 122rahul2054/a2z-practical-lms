package com.chemistryacademy.lms.controller;

import com.chemistryacademy.lms.model.*;
import com.chemistryacademy.lms.repo.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminPracticalController {
    private final PracticalRepository practicals; private final CourseRepository courses;
    public AdminPracticalController(PracticalRepository p,CourseRepository c){practicals=p;courses=c;}
    public record PracticalRequest(Integer practicalNumber,String title,String topic,String aim,String procedureText,String observations,String result,String precautions,Boolean published) {}
    @PutMapping("/courses/{courseId}/practicals/{practicalId}")
    public CourseController.PracticalView update(@PathVariable Long courseId,@PathVariable Long practicalId,@RequestBody PracticalRequest req) {
        Practical p=practicals.findByIdAndCourseId(practicalId,courseId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Practical not found"));
        if(req.title()!=null)p.setTitle(req.title()); if(req.topic()!=null)p.setTopic(req.topic());
        if(req.aim()!=null)p.setAim(req.aim()); if(req.procedureText()!=null)p.setProcedureText(req.procedureText());
        if(req.observations()!=null)p.setObservations(req.observations()); if(req.result()!=null)p.setResult(req.result());
        if(req.precautions()!=null)p.setPrecautions(req.precautions()); if(req.published()!=null)p.setPublished(req.published());
        practicals.save(p);
        return new CourseController.PracticalView(p.getId(),p.getPracticalNumber(),p.getTitle(),p.getTopic(),p.getAim(),p.getProcedureText(),p.getObservations(),p.getResult(),p.getPrecautions());
    }
}
