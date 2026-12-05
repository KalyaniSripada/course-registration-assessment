package com.assessment.registration.model;

import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

public class CourseOffering {

    private String courseId;

    private int capacity;

    private String prerequisiteCourseId;

    private final Set<String> enrolledLearners =
            new LinkedHashSet<>();

    private final Queue<String> waitlist =
            new LinkedList<>();

    public CourseOffering(String courseId,
                          int capacity,
                          String prerequisiteCourseId) {

        this.courseId = courseId;
        this.capacity = capacity;
        this.prerequisiteCourseId = prerequisiteCourseId;
    }

    public String getCourseId() {
        return courseId;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getPrerequisiteCourseId() {
        return prerequisiteCourseId;
    }

    public Set<String> getEnrolledLearners() {
        return enrolledLearners;
    }

    public Queue<String> getWaitlist() {
        return waitlist;
    }
}