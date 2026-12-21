-- =============================================================
-- V4 — Discussion threads and posts (course-level + assignment-level)
--
-- Design: one thread belongs to a course (always) and optionally
-- to an assignment. Posts belong to a thread.
-- =============================================================

-- ── discussion_threads ───────────────────────────────────────
CREATE TABLE IF NOT EXISTS discussion_threads (
    id              BIGSERIAL       PRIMARY KEY,
    course_id       BIGINT          NOT NULL REFERENCES courses(id),
    assignment_id   BIGINT                   REFERENCES assignments(id),
    created_by_id   BIGINT          NOT NULL REFERENCES users(id),
    title           VARCHAR(300)    NOT NULL,
    created_at      TIMESTAMP,
    updated_at      TIMESTAMP
);

-- ── discussion_posts ─────────────────────────────────────────
CREATE TABLE IF NOT EXISTS discussion_posts (
    id          BIGSERIAL   PRIMARY KEY,
    thread_id   BIGINT      NOT NULL REFERENCES discussion_threads(id),
    author_id   BIGINT      NOT NULL REFERENCES users(id),
    body        TEXT        NOT NULL,
    created_at  TIMESTAMP,
    updated_at  TIMESTAMP
);
