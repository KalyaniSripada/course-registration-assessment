package com.assessment.registration.controller;

import com.assessment.registration.dto.DropRequest;
import com.assessment.registration.dto.EnrollRequest;
import com.assessment.registration.dto.EnrollmentResponse;
import com.assessment.registration.model.CourseOffering;
import com.assessment.registration.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.assessment.registration.dto.CourseStatusResponse;

@RestController
@RequestMapping("/api/course")
public class RegistrationController {

    private final EnrollmentService service;

    public RegistrationController(
            EnrollmentService service) {
        this.service = service;
    }

    @PostMapping("/enroll")
    public EnrollmentResponse enroll(
            @Valid
            @RequestBody EnrollRequest request) {

        return service.enroll(
                request.learnerId());
    }

    @PostMapping("/drop")
    public EnrollmentResponse drop(
            @Valid
            @RequestBody DropRequest request) {

        return service.drop(
                request.learnerId());
    }

   @GetMapping("/status")
public CourseStatusResponse status() {

    return service.getCourseStatus();
}
}