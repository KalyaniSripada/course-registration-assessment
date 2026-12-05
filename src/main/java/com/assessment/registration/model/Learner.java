package com.assessment.registration.model;

import java.util.Set;

public class Learner {

    private String learnerId;

    private Set<String> completedCourses;

    public Learner(String learnerId,
                   Set<String> completedCourses) {
        this.learnerId = learnerId;
        this.completedCourses = completedCourses;
    }

    public String getLearnerId() {
        return learnerId;
    }

    public Set<String> getCompletedCourses() {
        return completedCourses;
    }
}