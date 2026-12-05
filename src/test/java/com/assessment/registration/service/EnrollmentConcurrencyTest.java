package com.assessment.registration.service;

import com.assessment.registration.config.CourseConfig;
import com.assessment.registration.dto.CourseStatusResponse;
import com.assessment.registration.repository.RegistrationRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnrollmentConcurrencyTest {

    @Test
    void shouldNotExceedCapacity()
            throws Exception {

        CourseConfig courseConfig =
            new CourseConfig("CS101", 2, "JAVA_BASIC");
        RegistrationRepository repository =
            new RegistrationRepository(courseConfig);

        EnrollmentService service =
                new EnrollmentService(repository);

        ExecutorService executorService =
                Executors.newFixedThreadPool(3);
        CountDownLatch ready =
                new CountDownLatch(3);
        CountDownLatch start =
                new CountDownLatch(1);

        try {
            List<Future<?>> enrollments = new ArrayList<>();
            for (String learnerId : List.of("L1", "L2", "L3")) {
                enrollments.add(executorService.submit(() -> {
                    ready.countDown();
                    if (!start.await(5, TimeUnit.SECONDS)) {
                        throw new IllegalStateException("Timed out waiting to start");
                    }
                    service.enroll(learnerId);
                    return null;
                }));
            }

            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            for (Future<?> enrollment : enrollments) {
                enrollment.get(5, TimeUnit.SECONDS);
            }

            assertEquals(
                    2,
                    service.getCourseStatus()
                            .enrolledLearners()
                            .size());
        } finally {
            start.countDown();
            executorService.shutdownNow();
            executorService.awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    @Test
    void shouldReturnConsistentStatusDuringConcurrentMutations()
            throws Exception {

        CourseConfig courseConfig =
                new CourseConfig("CS101", 2, "JAVA_BASIC");
        RegistrationRepository repository =
                new RegistrationRepository(courseConfig);
        EnrollmentService service =
                new EnrollmentService(repository);

        ExecutorService executorService =
                Executors.newFixedThreadPool(2);
        CountDownLatch ready =
                new CountDownLatch(2);
        CountDownLatch start =
                new CountDownLatch(1);

        try {
            Future<?> mutation = executorService.submit(() -> {
                ready.countDown();
                if (!start.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Timed out waiting to start");
                }
                for (int iteration = 0; iteration < 1_000; iteration++) {
                    service.enroll("L1");
                    service.drop("L1");
                }
                return null;
            });

            Future<?> statusRead = executorService.submit(() -> {
                ready.countDown();
                if (!start.await(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Timed out waiting to start");
                }
                for (int iteration = 0; iteration < 1_000; iteration++) {
                    CourseStatusResponse status = service.getCourseStatus();
                    assertTrue(status.enrolledLearners().size() <= status.capacity());
                    assertTrue(Collections.disjoint(
                            status.enrolledLearners(),
                            status.waitlist()));
                }
                return null;
            });

            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            mutation.get(10, TimeUnit.SECONDS);
            statusRead.get(10, TimeUnit.SECONDS);
        } finally {
            start.countDown();
            executorService.shutdownNow();
            executorService.awaitTermination(5, TimeUnit.SECONDS);
        }
    }
}