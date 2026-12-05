package com.assessment.registration.dto;

import jakarta.validation.constraints.NotBlank;

public record DropRequest(
        @NotBlank
        String learnerId) {
}