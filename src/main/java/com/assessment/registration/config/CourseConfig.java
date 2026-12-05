package com.assessment.registration.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CourseConfig {

    private final String courseId;

    private final int capacity;

    private final String prerequisite;

    public CourseConfig(
            @Value("${course.id}") String courseId,
            @Value("${course.capacity}") int capacity,
            @Value("${course.prerequisite}") String prerequisite) {
        this.courseId = courseId;
        this.capacity = capacity;
        this.prerequisite = prerequisite;
    }

    public String getCourseId() {
        return courseId;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getPrerequisite() {
        return prerequisite;
    }
}