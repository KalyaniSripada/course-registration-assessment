package com.assessment.registration.repository;

import com.assessment.registration.config.CourseConfig;
import com.assessment.registration.model.CourseOffering;
import com.assessment.registration.model.Learner;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class RegistrationRepository {

    private final Map<String, Learner> learners =
            new ConcurrentHashMap<>();

    private final CourseOffering courseOffering;

    public RegistrationRepository(CourseConfig config) {

        this.courseOffering =
                new CourseOffering(
                        config.getCourseId(),
                        config.getCapacity(),
                        config.getPrerequisite());

        loadLearners();
    }

    private void loadLearners() {

        learners.put(
                "L1",
                new Learner(
                        "L1",
                        Set.of("JAVA_BASIC")));

        learners.put(
                "L2",
                new Learner(
                        "L2",
                        Set.of("JAVA_BASIC")));

        learners.put(
                "L3",
                new Learner(
                        "L3",
                        Set.of("JAVA_BASIC")));

        learners.put(
                "L4",
                new Learner(
                        "L4",
                        Set.of()));
    }

    public Learner getLearner(String learnerId) {
        return learners.get(learnerId);
    }

    public CourseOffering getCourseOffering() {
        return courseOffering;
    }
}