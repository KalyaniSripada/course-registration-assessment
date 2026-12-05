# Course Registration Scope Scorecard

## Basis

The referenced `Course-Registration-Rubric-Score.md` template was not present in the supplied workspace. This evidence-based scorecard rates the stated candidate expectations using `Met`, `Partially met`, or `Not met`; these labels are not claimed to be official rubric scores.

## Ratings

| Area | Rating | Evidence |
| --- | --- | --- |
| Scope control | Met | One configured offering; no frontend, catalog, payment, identity, persistence, or deployment additions. See `README.md` and `docs/DESIGN_SPEC.md`. |
| Enrollment, drop, and FIFO promotion | Met | `EnrollmentServiceTest` covers enrollment, prerequisite rejection, duplicate prevention, waitlisting, drops, eligible promotion, and skipping an ineligible queue head. |
| Capacity and concurrency | Met | `EnrollmentConcurrencyTest` starts three enrollment workers together, verifies the configured capacity of two, and reads status while enroll/drop mutations run. Enrollment, drop, and status snapshots share a service lock. |
| Design and assumptions | Met | `docs/DESIGN_SPEC.md` describes the service boundary, API, invariants, one-prerequisite assumption, FIFO skip behavior, and single-instance lock tradeoff. |
| AI use and verification record | Met | `docs/AI_USAGE_RECORD.md` records prompts, response summaries, accepted edits, impacted decisions/files, and the `mvn clean test` result. |
| Setup and run instructions | Met | `README.md` lists Java/Maven requirements, run/test commands, and API examples. |
| Limitations and follow-up risks | Met | `docs/LIMITATIONS.md` records in-memory reset behavior, fixed sample data, no auth, and single-process concurrency boundaries. |

## Verification

Command: `mvn clean test`

Result: 13 tests passed; 0 failures, 0 errors, 0 skipped.
