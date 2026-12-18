-- =============================================================
-- V3 — Add tables and columns that existed in code but were
--      never created because the DB was built by ddl-auto=update
--      before Flyway was introduced.
-- =============================================================

-- ── password_reset_tokens ────────────────────────────────────
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id         BIGSERIAL    PRIMARY KEY,
    user_id    BIGINT       NOT NULL REFERENCES users(id),
    code       VARCHAR(10)  NOT NULL,
    expires_at TIMESTAMP    NOT NULL,
    used       BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- ── stored_file_name column on course_materials ──────────────
ALTER TABLE course_materials
    ADD COLUMN IF NOT EXISTS stored_file_name VARCHAR(255);

-- ── retakes_allowed column on quizzes ───────────────────────
ALTER TABLE quizzes
    ADD COLUMN IF NOT EXISTS retakes_allowed BOOLEAN;

-- ── assignments ──────────────────────────────────────────────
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

-- ── assignment_submissions ───────────────────────────────────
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
