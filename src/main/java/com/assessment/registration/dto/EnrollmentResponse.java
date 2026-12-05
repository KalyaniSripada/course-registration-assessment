package com.assessment.registration.dto;

public record EnrollmentResponse(
        String learnerId,
        String status,
        String message) {
}