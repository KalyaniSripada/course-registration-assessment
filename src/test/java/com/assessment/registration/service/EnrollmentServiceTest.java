package com.assessment.registration.service;

import com.assessment.registration.config.CourseConfig;
import com.assessment.registration.dto.EnrollmentResponse;
import com.assessment.registration.model.CourseOffering;
import com.assessment.registration.repository.RegistrationRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnrollmentServiceTest {

    private EnrollmentService service;
        private RegistrationRepository repository;

    @BeforeEach
    void setup() {
        CourseConfig courseConfig =
                new CourseConfig("CS101", 2, "JAVA_BASIC");
        repository = new RegistrationRepository(courseConfig);
        service = new EnrollmentService(repository);
    }

    @Test
    void shouldEnrollLearner() {

        EnrollmentResponse response =
                service.enroll("L1");

        assertEquals(
                "ENROLLED",
                response.status());
    }

    @Test
    void shouldRejectLearnerWithoutPrerequisite() {

        EnrollmentResponse response =
                service.enroll("L4");

        assertEquals(
                "REJECTED",
                response.status());
    }

    @Test
    void shouldPreventDuplicateEnrollment() {

        service.enroll("L1");

        EnrollmentResponse response =
                service.enroll("L1");

        assertEquals(
                "DUPLICATE",
                response.status());
    }

    @Test
    void shouldWaitlistWhenCourseFull() {

        service.enroll("L1");
        service.enroll("L2");

        EnrollmentResponse response =
                service.enroll("L3");

        assertEquals(
                "WAITLISTED",
                response.status());
    }

    @Test
    void shouldDropLearner() {

        service.enroll("L1");

        EnrollmentResponse response =
                service.drop("L1");

        assertEquals(
                "DROPPED",
                response.status());
    }

    @Test
    void shouldHandleInvalidDrop() {

        EnrollmentResponse response =
                service.drop("UNKNOWN");

        assertEquals(
                "NOT_FOUND",
                response.status());
    }

    @Test
    void shouldPromoteFirstWaitlistedLearner() {

        service.enroll("L1");
        service.enroll("L2");
        service.enroll("L3");

        service.drop("L1");

        assertTrue(
                service.getCourseStatus()
                        .enrolledLearners()
                        .contains("L3"));
    }

    @Test
    void shouldSkipIneligibleLearnerAtFrontOfWaitlist() {

        CourseOffering course = repository.getCourseOffering();
        course.getEnrolledLearners().add("L1");
        course.getWaitlist().offer("L4");
        course.getWaitlist().offer("L3");

        EnrollmentResponse response = service.drop("L1");

        assertEquals("DROPPED", response.status());
        assertEquals(
                List.of("L3"),
                service.getCourseStatus().enrolledLearners());
        assertTrue(service.getCourseStatus().waitlist().isEmpty());
    }
}