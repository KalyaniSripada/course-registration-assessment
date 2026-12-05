package com.assessment.registration.dto;

public record ApiResponse<T>(
        String status,
        T data,
        String message) {
}
