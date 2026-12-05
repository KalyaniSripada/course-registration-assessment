package com.assessment.registration.dto;

import jakarta.validation.constraints.NotBlank;

public record EnrollRequest(
        @NotBlank
        String learnerId) {
}