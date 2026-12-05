package com.assessment.registration.dto;

import java.util.List;

public record CourseStatusResponse(
        String courseId,
        int capacity,
        List<String> enrolledLearners,
        List<String> waitlist) {
}