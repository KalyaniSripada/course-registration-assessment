# Course Registration Assessment

A Spring Boot REST API for enrolling learners in a course, maintaining a FIFO waitlist, dropping an enrollment, and promoting the next eligible learner.

## Requirements

- Java 17
- Maven

## Run

From the project root:

```bash
mvn spring-boot:run
```

The service listens on `http://localhost:8081`.

## Test

```bash
mvn test
```

## API

All API routes return JSON except the plain-text health endpoint. Enrollment and drop outcomes are returned with HTTP `200`; inspect the response `status` field for business outcomes such as `REJECTED` or `NOT_FOUND`.

### Health check

`GET /`

Example:

```bash
curl http://localhost:8081/
```

Response (`200 OK`):

```text
Course Registration Service Running
```

### Enroll a learner

`POST /api/course/enroll`

Request body:

```json
{
	"learnerId": "L1"
}
```

Example:

```bash
curl -X POST http://localhost:8081/api/course/enroll \
	-H "Content-Type: application/json" \
	-d '{"learnerId":"L1"}'
```

Response (`200 OK`):

```json
{
	"learnerId": "L1",
	"status": "ENROLLED",
	"message": "Enrollment successful"
}
```

Possible business statuses are `ENROLLED`, `WAITLISTED`, `REJECTED`, `DUPLICATE`, and `NOT_FOUND`. For example, after the two available seats are filled, learner `L3` receives:

```json
{
	"learnerId": "L3",
	"status": "WAITLISTED",
	"message": "Added to FIFO waitlist"
}
```

### Drop an enrollment

`POST /api/course/drop`

Request body:

```json
{
	"learnerId": "L1"
}
```

Example:

```bash
curl -X POST http://localhost:8081/api/course/drop \
	-H "Content-Type: application/json" \
	-d '{"learnerId":"L1"}'
```

Response (`200 OK`):

```json
{
	"learnerId": "L1",
	"status": "DROPPED",
	"message": "Learner dropped successfully"
}
```

Dropping an enrolled learner automatically promotes the first eligible learner on the FIFO waitlist. If the learner is not currently enrolled, the response status is `NOT_FOUND`.

### Get course status

`GET /api/course/status`

Example:

```bash
curl http://localhost:8081/api/course/status
```

Response (`200 OK`):

```json
{
	"courseId": "CS101",
	"capacity": 2,
	"enrolledLearners": ["L1", "L2"],
	"waitlist": ["L3"]
}
```

### Validation errors

Both POST requests require a non-blank `learnerId`. A missing or blank value returns HTTP `400 Bad Request`:

```json
{
	"error": "Invalid request"
}
```

## Sample data and rules

- Course `CS101` has a capacity of 2 and requires prerequisite `JAVA_BASIC`.
- Learners `L1`, `L2`, and `L3` have completed the prerequisite; `L4` has not.
- Enrolling `L4` returns status `REJECTED` with message `Prerequisite not satisfied`.
- Duplicate enrollments are rejected with status `DUPLICATE`.
- Waitlist order is FIFO. Ineligible waitlisted learners are skipped during promotion.
