# Tasks: MVC-вебінтерфейс онлайн-школи мов

**Input**: Design documents from `/specs/004-mvc-web-interface/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project initialization and dependency setup

- [ ] T001 Add Javalin 6.x, Jackson Databind 2.x and compatible slf4j-simple 2.x dependencies to pom.xml
- [ ] T002 Configure Maven execution for LanguageSchoolApp and JDK 21 in pom.xml
- [ ] T003 Create static web resource structure in src/main/resources/public/ for index.html, script.js and style.css
- [ ] T004 Keep the concrete task prompt in specs/004-mvc-web-interface/specify-prompt.md and verify it matches the approved task scope

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core MVC, persistence and infrastructure required before any user story

**CRITICAL**: No user story work can begin until this phase is complete

- [ ] T005 Add the CRUD-neutral Lesson constructor and immutable id/topic access needed for HTTP payloads in src/main/java/Lesson.java
- [ ] T006 Extend src/main/java/LessonPersistence.java with read, insert, update and delete operations while retaining saveLessons for compatibility
- [ ] T007 Implement parameterized insert, update and delete operations plus transaction rollback in src/main/java/SQLiteLessonPersistence.java
- [ ] T008 Replace the demo-only Course state operations with lesson CRUD, validation, persistence synchronization and Ukrainian failure results in src/main/java/Course.java
- [ ] T009 Create src/main/java/LessonOperationResult.java to represent success/data or Ukrainian domain failure without HTTP status
- [ ] T010 Create src/main/java/LanguageSchoolWebView.java to map operation results to neutral HTTP response codes and JSON data
- [ ] T011 Create src/main/java/LanguageSchoolController.java to accept request data and invoke Course CRUD operations without SQL or web-framework APIs
- [ ] T012 Create src/main/java/LanguageSchoolWebServer.java with framework-neutral start(controller, port) contract
- [ ] T013 Create src/main/java/JavalinLanguageSchoolWebServer.java as the only Javalin/Jackson adapter and port 8080 route registrar
- [ ] T014 Bind LessonPersistence, Course and LanguageSchoolWebServer implementations in src/main/java/LanguageSchoolModule.java
- [ ] T015 Replace the console/static-page launch scenario with Guice startup that creates the B1 course and starts the web server in src/main/java/LanguageSchoolApp.java
- [ ] T016 Add unit coverage for domain CRUD, immutable id behavior and persistence failures in src/test/java/CoursePersistenceTest.java and src/test/java/LessonTest.java
- [ ] T017 [P] Add SQLite transaction and atomic CRUD coverage in src/test/java/SQLiteLessonPersistenceTest.java

**Checkpoint**: Foundation ready - user story implementation can now begin

---

## Phase 3: User Story 1 - Перегляд занять (Priority: P1) 🎯 MVP

**Goal**: Open the local page and load the actual lesson list from SQLite through GET

**Independent Test**: After starting the app, GET /api/languageschool returns 200 and the page shows either the lesson table or "Занять ще немає"

### Tests for User Story 1

- [ ] T018 [P] [US1] Add route and static-resource tests for GET /api/languageschool and / in src/test/java/LanguageSchoolWebServerTest.java
- [ ] T019 [P] [US1] Add view tests for empty and populated read results in src/test/java/LanguageSchoolWebViewTest.java

### Implementation for User Story 1

- [ ] T020 [US1] Implement Course reading and SQLite initialization/loading on startup in src/main/java/Course.java
- [ ] T021 [US1] Implement GET /api/languageschool and static resource serving in src/main/java/JavalinLanguageSchoolWebServer.java
- [ ] T022 [US1] Create the lesson table, empty-state text and messages container in src/main/resources/public/index.html
- [ ] T023 [US1] Implement initial GET and table rendering only in src/main/resources/public/script.js
- [ ] T024 [P] [US1] Add the minimalist black/white style with an accent and distinct delete button in src/main/resources/public/style.css

**Checkpoint**: User Story 1 is independently functional and supplies the MVP

---

## Phase 4: User Story 2 - Додавання заняття (Priority: P1)

**Goal**: Create a lesson with valid id and topic and persist it in SQLite

**Independent Test**: POST with valid data returns 201, and a subsequent GET and database restart retain the created lesson

### Tests for User Story 2

- [ ] T025 [P] [US2] Add model tests for required fields, duplicate id and successful add in src/test/java/CoursePersistenceTest.java
- [ ] T026 [P] [US2] Add POST route and JSON validation tests in src/test/java/LanguageSchoolWebServerTest.java

### Implementation for User Story 2

- [ ] T027 [US2] Implement addLesson validation and persistence-before-memory update in src/main/java/Course.java
- [ ] T028 [US2] Implement POST /api/languageschool JSON parsing and 201/400/409/500 mapping in src/main/java/JavalinLanguageSchoolWebServer.java
- [ ] T029 [US2] Add the add form and POST submission handler in src/main/resources/public/index.html and src/main/resources/public/script.js
- [ ] T030 [US2] Add success/error rendering for add responses in src/main/resources/public/script.js

**Checkpoint**: User Stories 1 and 2 work independently and together

---

## Phase 5: User Story 3 - Виправлення заняття (Priority: P2)

**Goal**: Update only the topic of an existing lesson without allowing id changes

**Independent Test**: PUT for a valid lesson returns 200 and preserves the lesson id after rereading; mismatched id and missing lesson return 400/404

### Tests for User Story 3

- [ ] T031 [P] [US3] Add model tests for topic validation, immutable id and missing lessons in src/test/java/CoursePersistenceTest.java
- [ ] T032 [P] [US3] Add PUT route tests for matching id, mismatched id and missing lesson in src/test/java/LanguageSchoolWebServerTest.java

### Implementation for User Story 3

- [ ] T033 [US3] Implement updateLesson in src/main/java/Course.java and parameterized update in src/main/java/SQLiteLessonPersistence.java
- [ ] T034 [US3] Implement PUT /api/languageschool/{id} and route id/body validation in src/main/java/JavalinLanguageSchoolWebServer.java
- [ ] T035 [US3] Add the edit form with a read-only id and topic field in src/main/resources/public/index.html
- [ ] T036 [US3] Add edit loading, PUT submission and automatic reload after success in src/main/resources/public/script.js

**Checkpoint**: User Stories 1-3 are independently testable and persist agreed state

---

## Phase 6: User Story 4 - Видалення заняття (Priority: P2)

**Goal**: Delete exactly one selected lesson and return a clear result

**Independent Test**: DELETE for an existing lesson returns 200 and removes only that SQLite row; repeating it returns 404

### Tests for User Story 4

- [ ] T037 [P] [US4] Add model tests for successful and repeated deletion in src/test/java/CoursePersistenceTest.java
- [ ] T038 [P] [US4] Add DELETE route tests for existing and missing lesson ids in src/test/java/LanguageSchoolWebServerTest.java

### Implementation for User Story 4

- [ ] T039 [US4] Implement deleteLesson so only the selected row is removed and memory stays synchronized in src/main/java/Course.java
- [ ] T040 [US4] Implement DELETE /api/languageschool/{id} and 200/404/409/500 mapping in src/main/java/JavalinLanguageSchoolWebServer.java
- [ ] T041 [US4] Add visually distinct delete actions and confirmation handling in src/main/resources/public/index.html and src/main/resources/public/script.js
- [ ] T042 [US4] Reload lessons after successful deletion and leave the table unchanged after server rejection in src/main/resources/public/script.js

**Checkpoint**: The complete independent CRUD increment is ready for final validation

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Documentation, diagrams, startup behavior and final validation

- [ ] T043 Add model-view-controller namespaces and read/change flows to docs/class.mmd and docs/sequence.mmd
- [ ] T044 [P] Create infrastructure, service and database package/component relationships in docs/component.puml
- [ ] T045 Replace console/static-page documentation with MVC startup, routes and verification in README.md
- [ ] T046 Remove console scenario and static HTML generation calls from src/main/java/LanguageSchoolApp.java and ensure no change-state console input remains
- [ ] T047 Add occupied-port handling and concise console termination behavior to src/main/java/JavalinLanguageSchoolWebServer.java and src/main/java/LanguageSchoolApp.java
- [ ] T048 [P] Add static resource and server startup integration checks to src/test/java/LanguageSchoolWebServerTest.java
- [ ] T049 Run mvn test and fix all model, persistence, controller, view and route regressions
- [ ] T050 Run mvn package and validate the packaged Maven application
- [ ] T051 Run the quickstart checks from specs/004-mvc-web-interface/quickstart.md on localhost:8080 and verify empty DB, CRUD, persistence and occupied port behavior

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies - can start immediately
- **Foundational (Phase 2)**: Depends on Setup completion - BLOCKS all user stories
- **User Stories (Phase 3+)**: All depend on Foundational phase completion
- **Polish (Final Phase)**: Depends on all desired user stories being complete

### User Story Dependencies

- **US1 (P1)**: Can start after Foundational - No dependency on US2-US4
- **US2 (P1)**: Can start after Foundational - Integrates with US1 view but must be independently testable
- **US3 (P2)**: Can start after Foundational - Integrates with shared read/list behavior
- **US4 (P2)**: Can start after Foundational - Integrates with shared read/list behavior

### Within Each User Story

- Tests are written before implementation and must fail before implementation
- Domain/model tasks before controller and route integration
- Controller/view tasks before web route and static UI integration
- Each story must pass its independent test before moving to the next

---

## Parallel Opportunities

- T002-T003 can proceed in parallel after dependency versions are selected
- T016 and T017 can proceed in parallel in different test files
- US1 route/static test and view test (T018-T019) can run in parallel
- US1 style (T024) is independent of route implementation and can run in parallel
- US2 tests T025-T026 can run in parallel
- US3 tests T031-T032 can run in parallel
- US4 tests T037-T038 can run in parallel
- User stories US1-US4 can proceed concurrently after Phase 2 by separate implementers
- Documentation and static integration tasks T043-T049 have few file conflicts and may run in parallel

---

## Parallel Example: User Story 1

```text
Task: "T018 [P] [US1] Add route and static-resource tests"
Task: "T019 [P] [US1] Add view tests for empty and populated read results"
Task: "T024 [P] [US1] Add the minimalist style"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational
3. Complete Phase 3: User Story 1
4. STOP and VALIDATE: start localhost:8080 and verify empty DB or actual SQLite rows

### Incremental Delivery

1. Setup + Foundational -> MVC and persistence foundation ready
2. Add US1 -> Validate read-only MVP
3. Add US2 -> Validate create flow
4. Add US3 -> Validate update flow
5. Add US4 -> Validate delete flow and final CRUD behavior

### Parallel Team Strategy

1. Team completes Setup and Foundational together
2. Developer A: US1 read/page
3. Developer B: US2 create
4. Developer C: US3 update
5. Developer D: US4 delete
6. Complete documentation and cross-cutting validation together

---

## Notes

- [P] tasks = different files and no dependency on incomplete tasks
- [Story] label appears only in user story phases
- Every task in this file starts with a checkbox and sequential task ID
- Exact file paths are included for setup, foundation, user stories and polish
