## AI Usage Record

### Prompts and response summaries

- Engineering prompt recorded during implementation: "Generate thread-safe FIFO waitlist service using Spring Boot."
- Task brief: implement only one offering's enrollment, drop, and waitlist-promotion slice; avoid unrelated registration-product features; provide focused tests, design, setup, limitations, and an AI-use record.
- Follow-up review prompt: "Address gaps", referring to the review findings for unlocked status reads, missing coverage for an ineligible learner at the waitlist front, weak concurrency coordination, and missing rubric evidence.
- Relevant AI response summary: use a `ReentrantLock` around state operations; skip ineligible waitlist entries until an eligible candidate is promoted; synchronize concurrency-test workers with a start gate; verify the result with focused and full Maven tests.

### Decisions and independent review

- Accepted with edits: the lock-based design. Review found that the status endpoint also reads mutable collections, so it now takes the same lock as enrollment and drop before copying the response snapshot.
- Accepted with edits: the waitlist-skip rule. A focused test seeds an ineligible learner at the queue front and verifies that the next eligible learner is promoted.
- Accepted with edits: the concurrency tests now release ready workers together, wait for each future, and shut down executors in `finally`. A second test reads status snapshots while enrollment/drop mutations run and checks capacity and disjoint enrollment/waitlist membership.
- No frontend, catalog, payment, identity, persistence, or deployment work was added because it is outside the task scope.

### Suggestions rejected

No AI suggestions were accepted without review.

Suggestions that would have expanded the solution beyond the stated scope (database persistence, learner management APIs, notifications, frontend, or multi-course support) were intentionally not implemented because they were outside the bounded feature requested by the assessment.

### Files and decisions informed

- `EnrollmentService.java`: serialized status snapshots in addition to state mutations.
- `EnrollmentServiceTest.java`: test for skipping an ineligible queue head.
- `EnrollmentConcurrencyTest.java`: deterministic worker start and future completion checks.
- `DESIGN_SPEC.md` and `LIMITATIONS.md`: reflect the final synchronization approach and its single-instance boundary.
- `Course-Registration-Rubric-Score.md`: evidence summary against the task brief; the referenced rubric template was not present in the supplied workspace.

### Verification evidence

Command run from the project root:

```powershell
mvn clean test
```

Result: all 13 tests passed with 0 failures, 0 errors, and 0 skipped. The service tests cover enrollment, prerequisite rejection, duplicates, waitlisting, drops, eligible promotion, and ineligible-front skipping. The concurrency tests verify capacity under a synchronized start and consistent status reads during concurrent mutations. The controller tests cover enrollment and `/v3/api-docs`; the application context test also passes.

The AI suggestions were reviewed against the service rules and actual code before acceptance; passing tests are recorded as verification evidence, not as a substitute for that review.