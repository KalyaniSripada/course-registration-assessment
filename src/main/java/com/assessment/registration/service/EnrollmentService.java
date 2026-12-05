package com.assessment.registration.service;

import com.assessment.registration.dto.CourseStatusResponse;
import com.assessment.registration.dto.EnrollmentResponse;
import com.assessment.registration.model.CourseOffering;
import com.assessment.registration.model.EnrollmentStatus;
import com.assessment.registration.model.Learner;
import com.assessment.registration.repository.RegistrationRepository;
import org.springframework.stereotype.Service;
import com.assessment.registration.dto.CourseStatusResponse;
import java.util.List;

import java.util.concurrent.locks.ReentrantLock;

@Service
public class EnrollmentService {

    private final RegistrationRepository repository;

    private final ReentrantLock lock =
            new ReentrantLock();

    public EnrollmentService(
            RegistrationRepository repository) {
        this.repository = repository;
    }

    public EnrollmentResponse enroll(
            String learnerId) {

        lock.lock();

        try {

            Learner learner =
                    repository.getLearner(learnerId);

            if (learner == null) {

                return new EnrollmentResponse(
                        learnerId,
                        EnrollmentStatus.NOT_FOUND.name(),
                        "Learner not found");
            }

            CourseOffering course =
                    repository.getCourseOffering();

            if (course.getEnrolledLearners()
                    .contains(learnerId)
                    || course.getWaitlist()
                    .contains(learnerId)) {

                return new EnrollmentResponse(
                        learnerId,
                        EnrollmentStatus.DUPLICATE.name(),
                        "Learner already enrolled or waitlisted");
            }

            boolean eligible =
                    learner.getCompletedCourses()
                            .contains(
                                    course.getPrerequisiteCourseId());

            if (!eligible) {

                return new EnrollmentResponse(
                        learnerId,
                        EnrollmentStatus.REJECTED.name(),
                        "Prerequisite not satisfied");
            }

            if (course.getEnrolledLearners()
                    .size() < course.getCapacity()) {

                course.getEnrolledLearners()
                        .add(learnerId);

                return new EnrollmentResponse(
                        learnerId,
                        EnrollmentStatus.ENROLLED.name(),
                        "Enrollment successful");
            }

            course.getWaitlist()
                    .offer(learnerId);

            return new EnrollmentResponse(
                    learnerId,
                    EnrollmentStatus.WAITLISTED.name(),
                    "Added to FIFO waitlist");

        } finally {
            lock.unlock();
        }
    }

    public EnrollmentResponse drop(
            String learnerId) {

        lock.lock();

        try {

            CourseOffering course =
                    repository.getCourseOffering();

            if (!course.getEnrolledLearners()
                    .contains(learnerId)) {

                return new EnrollmentResponse(
                        learnerId,
                        EnrollmentStatus.NOT_FOUND.name(),
                        "Learner not enrolled");
            }

            course.getEnrolledLearners()
                    .remove(learnerId);

            promoteNextEligibleLearner();

            return new EnrollmentResponse(
                    learnerId,
                    EnrollmentStatus.DROPPED.name(),
                    "Learner dropped successfully");

        } finally {
            lock.unlock();
        }
    }

    private void promoteNextEligibleLearner() {

        CourseOffering course =
                repository.getCourseOffering();

        while (!course.getWaitlist().isEmpty()) {

            String candidate =
                    course.getWaitlist().poll();

            Learner learner =
                    repository.getLearner(candidate);

            if (learner == null) {
                continue;
            }

            boolean eligible =
                    learner.getCompletedCourses()
                            .contains(
                                    course.getPrerequisiteCourseId());

            if (eligible) {

                course.getEnrolledLearners()
                        .add(candidate);

                return;
            }
        }
    }

public CourseStatusResponse getCourseStatus() {

        lock.lock();

        try {
                CourseOffering course =
                                repository.getCourseOffering();

                return new CourseStatusResponse(
                                course.getCourseId(),
                                course.getCapacity(),
                                List.copyOf(course.getEnrolledLearners()),
                                List.copyOf(course.getWaitlist()));
        } finally {
                lock.unlock();
        }
}
}