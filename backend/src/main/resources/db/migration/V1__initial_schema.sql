-- =============================================================
-- V1 — Initial NGO LMS schema
-- Creates every table the JPA entities expect.
-- Run once against an empty ngo_bms database.
-- =============================================================

-- ── Users ────────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS users (
    id          BIGSERIAL    PRIMARY KEY,
    full_name   VARCHAR(150) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    password    TEXT         NOT NULL,
    phone_number VARCHAR(20),
    role        VARCHAR(50)  NOT NULL DEFAULT 'STUDENT',
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP,
    updated_at  TIMESTAMP
);

-- ── Password reset tokens ────────────────────────────────────
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id         BIGSERIAL    PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES users(id),
    code       VARCHAR(10)  NOT NULL,
    expires_at TIMESTAMP    NOT NULL,
    used       BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- ── Courses ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS courses (
    id            BIGSERIAL    PRIMARY KEY,
    title         VARCHAR(200) NOT NULL,
    description   TEXT,
    instructor_id BIGINT       REFERENCES users(id),
    duration      INTEGER,
    status        VARCHAR(30)  NOT NULL DEFAULT 'ACTIVE',
    created_at    TIMESTAMP,
    updated_at    TIMESTAMP
);

-- ── Course enrollments ───────────────────────────────────────
CREATE TABLE IF NOT EXISTS course_enrollments (
    id               BIGSERIAL   PRIMARY KEY,
    course_id        BIGINT      NOT NULL REFERENCES courses(id),
    user_id          BIGINT      NOT NULL REFERENCES users(id),
    enrollment_date  DATE,
    status           VARCHAR(30) NOT NULL DEFAULT 'ENROLLED',
    completion_date  DATE,
    created_at       TIMESTAMP,
    updated_at       TIMESTAMP,
    CONSTRAINT uq_course_user UNIQUE (course_id, user_id)
);

-- ── Course materials ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS course_materials (
    id                BIGSERIAL    PRIMARY KEY,
    course_id         BIGINT       NOT NULL REFERENCES courses(id),
    title             VARCHAR(200) NOT NULL,
    description       TEXT,
    file_url          VARCHAR(500) NOT NULL,
    stored_file_name  VARCHAR(255),
    material_type     VARCHAR(50),
    uploaded_at       TIMESTAMP,
    created_at        TIMESTAMP,
    updated_at        TIMESTAMP
);

-- ── Quizzes ──────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS quizzes (
    id               BIGSERIAL      PRIMARY KEY,
    course_id        BIGINT         NOT NULL REFERENCES courses(id),
    title            VARCHAR(200)   NOT NULL,
    description      TEXT,
    total_marks      NUMERIC(8,2)   NOT NULL,
    passing_marks    NUMERIC(8,2)   NOT NULL,
    duration_minutes INTEGER,
    retakes_allowed  BOOLEAN,
    type             VARCHAR(30)    NOT NULL DEFAULT 'QUIZ',
    created_at       TIMESTAMP,
    updated_at       TIMESTAMP
);

-- ── Quiz questions ───────────────────────────────────────────
CREATE TABLE IF NOT EXISTS quiz_questions (
    id             BIGSERIAL     PRIMARY KEY,
    quiz_id        BIGINT        NOT NULL REFERENCES quizzes(id),
    question_text  TEXT          NOT NULL,
    question_type  VARCHAR(50)   NOT NULL,
    marks          NUMERIC(8,2)  NOT NULL,
    question_order INTEGER,
    created_at     TIMESTAMP,
    updated_at     TIMESTAMP
);

-- ── Quiz options ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS quiz_options (
    id           BIGSERIAL  PRIMARY KEY,
    question_id  BIGINT     NOT NULL REFERENCES quiz_questions(id),
    option_text  TEXT       NOT NULL,
    is_correct   BOOLEAN    NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP,
    updated_at   TIMESTAMP
);

-- ── Quiz attempts ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS quiz_attempts (
    id           BIGSERIAL    PRIMARY KEY,
    quiz_id      BIGINT       NOT NULL REFERENCES quizzes(id),
    user_id      BIGINT       NOT NULL REFERENCES users(id),
    started_at   TIMESTAMP,
    submitted_at TIMESTAMP,
    score        NUMERIC(8,2),
    status       VARCHAR(30)  NOT NULL DEFAULT 'IN_PROGRESS',
    created_at   TIMESTAMP,
    updated_at   TIMESTAMP
);

-- ── Quiz attempt answers ─────────────────────────────────────
CREATE TABLE IF NOT EXISTS quiz_attempt_answers (
    id                 BIGSERIAL  PRIMARY KEY,
    attempt_id         BIGINT     NOT NULL REFERENCES quiz_attempts(id),
    question_id        BIGINT     NOT NULL REFERENCES quiz_questions(id),
    selected_option_id BIGINT     REFERENCES quiz_options(id),
    correct            BOOLEAN    NOT NULL,
    selected_at        TIMESTAMP  NOT NULL,
    created_at         TIMESTAMP,
    updated_at         TIMESTAMP
);

-- ── Attendance ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS course_attendance (
    id           BIGSERIAL   PRIMARY KEY,
    course_id    BIGINT      NOT NULL REFERENCES courses(id),
    user_id      BIGINT      NOT NULL REFERENCES users(id),
    session_date DATE        NOT NULL,
    status       VARCHAR(20) NOT NULL,
    created_at   TIMESTAMP,
    updated_at   TIMESTAMP,
    CONSTRAINT uq_attendance_course_user_date UNIQUE (course_id, user_id, session_date)
);

-- ── Certificates ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS certificates (
    id            BIGSERIAL     PRIMARY KEY,
    course_id     BIGINT        NOT NULL REFERENCES courses(id),
    user_id       BIGINT        NOT NULL REFERENCES users(id),
    serial_number VARCHAR(40)   NOT NULL,
    issued_at     TIMESTAMP     NOT NULL,
    score         NUMERIC(8,2),
    description   TEXT,
    created_at    TIMESTAMP,
    updated_at    TIMESTAMP,
    CONSTRAINT uq_certificate_serial       UNIQUE (serial_number),
    CONSTRAINT uq_certificate_course_user  UNIQUE (course_id, user_id)
);

-- ── Assignments ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS assignments (
    id           BIGSERIAL     PRIMARY KEY,
    course_id    BIGINT        NOT NULL REFERENCES courses(id),
    title        VARCHAR(200)  NOT NULL,
    description  TEXT,
    due_date     TIMESTAMP,
    max_score    NUMERIC(8,2)  NOT NULL DEFAULT 100,
    status       VARCHAR(30)   NOT NULL DEFAULT 'OPEN',
    created_at   TIMESTAMP,
    updated_at   TIMESTAMP
);

CREATE TABLE IF NOT EXISTS assignment_submissions (
    id              BIGSERIAL     PRIMARY KEY,
    assignment_id   BIGINT        NOT NULL REFERENCES assignments(id),
    student_id      BIGINT        NOT NULL REFERENCES users(id),
    submission_text TEXT,
    file_url        VARCHAR(500),
    submitted_at    TIMESTAMP     NOT NULL,
    score           NUMERIC(8,2),
    feedback        TEXT,
    graded_at       TIMESTAMP,
    graded_by_id    BIGINT        REFERENCES users(id),
    status          VARCHAR(30)   NOT NULL DEFAULT 'SUBMITTED',
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP,
    CONSTRAINT uq_submission_assignment_student UNIQUE (assignment_id, student_id)
);
