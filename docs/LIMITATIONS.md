# Limitations

- **One course offering:** The repository initializes only `CS101`; there is no course management API or support for selecting among courses.
- **In-memory state:** Learners, enrollments, and the waitlist are held in memory and reset when the application restarts. Data is not shared across instances.
- **Fixed sample learners:** Only `L1` through `L4` are initialized. There is no learner creation, profile update, or prerequisite-management API.
- **One startup-configured offering:** Course ID, capacity, and prerequisite are read from application properties at startup, but only one offering exists and there is no runtime course-management API or configurable policy engine.
- **Single prerequisite:** Eligibility checks one prerequisite course ID (`JAVA_BASIC`); prerequisite combinations and equivalent-course rules are not supported.
- **No authentication or authorization:** Endpoints are publicly accessible and do not identify callers or restrict operations by role.
- **Single-instance concurrency guarantees:** A service lock protects enrollment, drop, and status snapshots within one application instance. It does not coordinate multiple instances or processes.
- **Basic error payloads:** Validation errors return a generic message, while unexpected errors expose the exception message; there is no consistent error schema or detailed field-level validation response.
- **No operational controls:** There is no pagination, audit history, metrics, or runtime course-management API. The HTTP port is configured as `8081` in application properties.