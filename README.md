# Q1 – Event Registration System

A small Maven project in which many participants register for conference sessions at the same time.

## How to run

```
mvn clean package
java -jar target/event-registration-system-1.0-SNAPSHOT.jar
```

`mvn clean package` compiles the code, runs all the JUnit tests and builds the JAR. A sample of the demo output is in `demo-output.txt`.

## Modules (part a)

| Package | Responsibility | Main classes |
|---|---|---|
| `com.event.participant` | Participant registration | `Participant`, `ParticipantRegistry` |
| `com.event.session` | Session management and capacity | `Session`, `SessionManager`, `RegistrationStatus` |
| `com.event.record` | Registration records | `RegistrationRecord`, `RecordRepository`, `InMemoryRecordRepository` |
| `com.event.registration` | Coordinates a registration and processes requests concurrently | `RegistrationRequest`, `RegistrationService`, `RegistrationProcessor` |
| `com.event` | Wires everything together and runs the demo | `App` |

- **Modularity:** each feature lives in its own package.
- **High cohesion:** every class has one job. `Session` only guards its own seats, and `RegistrationRecord` only holds the data of one record.
- **Low coupling:** `RegistrationService` gets its dependencies through its constructor and stores records through the `RecordRepository` interface, so the storage can be swapped (for example, for a database) without changing the service.
- **Encapsulation:** all fields are private, `Participant` and `RegistrationRecord` are immutable, and constructors validate their input.

## Concurrency and asynchronous programming (part b)

| Requirement | Where it is done |
|---|---|
| ExecutorService / thread pool | `RegistrationProcessor` runs 3 consumer threads (`worker-1..3`) from `Executors.newFixedThreadPool`. `App` uses a second pool of 4 producer threads. |
| CompletableFuture | `RegistrationProcessor.submit()` returns a `CompletableFuture<RegistrationRecord>`, and a worker completes it when the request is done. `App` submits requests with `supplyAsync`, chains them with `thenCompose` and `whenComplete`, and waits for all of them with `allOf`. |
| Producer-consumer | Producers put requests into a bounded `LinkedBlockingQueue` with `put()`. Workers take them with `take()`. When the queue is full, producers wait. A stop signal shuts the workers down cleanly. |
| Locks | `Session.register()` uses a `ReentrantLock`. The duplicate check, the capacity check and the add happen as one atomic step, so two threads can never take the last seat. `unlock()` is in `finally`. |

**Demonstration:** 12 requests go to sessions with capacities 3 and 2. The output shows different worker threads handling them. In the end, exactly 3/3 and 2/2 seats are filled, and every other request is recorded as a duplicate, full, or unknown-session record.

## Testing, TDD and code quality (part c)

**Test classes** (15 tests):

| Test class | What it checks |
|---|---|
| `SessionTest` | Valid registration, duplicate registration, registering up to capacity, full session, invalid capacity, and 100 concurrent threads competing for 10 seats (exactly 10 confirmed) |
| `ParticipantTest` | Valid participant, blank name, invalid email, registry stores a participant only once |
| `RegistrationServiceTest` | Confirmed, duplicate, session-full and unknown-session records |
| `RegistrationProcessorTest` | 50 asynchronous requests for 20 seats: 20 confirmed, 30 full, 50 records |

**Red-Green-Refactor** was used for the **session capacity** feature. The three stages are kept in `tdd-steps/`:

1. **RED:** `tdd-steps/1-red/` contains `SessionTest` (5 tests) and a stub `Session` that always returns `CONFIRMED`. Running `mvn test` gives 4 failures.
2. **GREEN:** `tdd-steps/2-green/Session.java` is the minimum code to pass: a `HashSet` with a duplicate check and a capacity check. All 5 tests pass.
3. **REFACTOR:** the final `src/main/java/com/event/session/Session.java` adds input validation and a `ReentrantLock`, so it is safe when many threads register at once. The concurrency test is added in this step. All tests stay green.

**SonarQube for IDE:**
1. In VS Code or IntelliJ, install the **SonarQube for IDE** extension.
2. Open the project, then open each Java file and check the Problems panel (Ctrl+Shift+M).
3. Take a screenshot of the findings.

Issues addressed in this code:
- No unused variables or imports.
- No raw generic types (`CompletableFuture<?>[]`).
- `InterruptedException` is never swallowed: the code always calls `Thread.currentThread().interrupt()`.
- Locks are always released in `finally`.
- Constructors validate their input.
- Shared state uses `ConcurrentHashMap` and `CopyOnWriteArrayList`.
- `RegistrationStatus` was moved into the session package to break a circular package dependency.

## Build automation, CI/CD and Git (part d)

- **Maven:** `pom.xml` configures Java 17, JUnit 5, Surefire (runs the tests) and the JAR plugin (sets the main class).
- **GitHub Actions:** `.github/workflows/maven-ci.yml` runs on every push and pull request. It builds and tests with `mvn clean package`, runs the concurrent demo and uploads the JAR as an artifact.
- **Git:** follow `GIT_STEPS.md` to build the history with feature branches and meaningful commits.
