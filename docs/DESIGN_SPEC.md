# Course Registration Design Specification

## Purpose and scope

Provide a REST API for enrolling learners in one course offering, dropping an enrollment, inspecting course status, and maintaining a FIFO waitlist.

## Application structure

- `controller`: exposes the course registration and health endpoints.
- `service`: applies eligibility, capacity, duplicate, drop, and waitlist-promotion rules.
- `repository`: holds the in-memory learner records and course offering.
- `model`: represents learners, the course offering, and enrollment outcomes.
- `dto`: defines API request and response payloads.
- `exception`: maps request validation and unexpected errors to HTTP responses.

## Configuration and sample data

- Spring Boot application name: `course-registration`.
- HTTP port: `8081`.
- Course: `CS101`, capacity `2`, prerequisite `JAVA_BASIC`.
- `L1`, `L2`, and `L3` have completed `JAVA_BASIC`; `L4` has not.
- Course ID, capacity, and prerequisite are read from `course.id`, `course.capacity`, and `course.prerequisite` at startup. The supplied values configure one offering; there is no runtime course-management API.
- Sample learner records are seeded by `RegistrationRepository` at startup. Enrollment and waitlist state is held in memory.

## API contract

| Method | Path | Purpose | Request |
| --- | --- | --- | --- |
| `GET` | `/` | Health text | None |
| `POST` | `/api/course/enroll` | Enroll or waitlist a learner | `{"learnerId":"L1"}` |
| `POST` | `/api/course/drop` | Drop an enrolled learner | `{"learnerId":"L1"}` |
| `GET` | `/api/course/status` | Read course, enrolled learners, and waitlist | None |

Enrollment and drop operations return an `EnrollmentResponse` containing `learnerId`, `status`, and `message`. The status endpoint returns `courseId`, `capacity`, `enrolledLearners`, and `waitlist`. Detailed examples are in the project README.

## Business rules

1. A learner must exist and have completed the course prerequisite to enroll.
2. A learner cannot be enrolled or waitlisted more than once.
3. If capacity is available, an eligible learner is enrolled immediately; otherwise, the learner joins the FIFO waitlist.
4. Dropping an enrolled learner frees a seat and triggers promotion of the first eligible waitlisted learner. Ineligible or missing waitlisted learners are removed from the queue and skipped until an eligible learner is found or the queue is empty.
5. Enrollment, drop, and status snapshot operations use the same `ReentrantLock`. This serializes mutations and ensures status collections are copied consistently within one application instance.
6. Request DTOs require a non-blank `learnerId`. Business outcomes are represented in the JSON `status` field; invalid request validation returns HTTP `400`.

## Invariants

- The number of enrolled learners does not exceed course capacity.
- A learner is not simultaneously enrolled and waitlisted.
- Waitlist promotion follows queue order, skipping candidates who are no longer eligible.
- A status response snapshots enrolled and waitlisted learners while holding the same service lock as mutations.