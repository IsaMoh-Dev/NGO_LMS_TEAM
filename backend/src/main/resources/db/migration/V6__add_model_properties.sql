-- =============================================================
-- V6 — Additional model properties across all major entities
-- All columns use ADD COLUMN IF NOT EXISTS so the migration
-- is safe to run even if some columns already exist.
-- =============================================================

-- ── courses ──────────────────────────────────────────────────
ALTER TABLE courses
    ADD COLUMN IF NOT EXISTS short_description  VARCHAR(500),
    ADD COLUMN IF NOT EXISTS thumbnail_url      VARCHAR(500),
    ADD COLUMN IF NOT EXISTS category           VARCHAR(100),
    ADD COLUMN IF NOT EXISTS level              VARCHAR(30),
    ADD COLUMN IF NOT EXISTS language           VARCHAR(50)  DEFAULT 'English',
    ADD COLUMN IF NOT EXISTS start_date         DATE,
    ADD COLUMN IF NOT EXISTS end_date           DATE,
    ADD COLUMN IF NOT EXISTS max_enrollments    INTEGER,
    ADD COLUMN IF NOT EXISTS certificate_enabled BOOLEAN     NOT NULL DEFAULT TRUE;

-- ── quizzes ──────────────────────────────────────────────────
ALTER TABLE quizzes
    ADD COLUMN IF NOT EXISTS instructions       TEXT,
    ADD COLUMN IF NOT EXISTS max_attempts       INTEGER,
    ADD COLUMN IF NOT EXISTS shuffle_questions  BOOLEAN      NOT NULL DEFAULT FALSE;

-- ── assignments ──────────────────────────────────────────────
ALTER TABLE assignments
    ADD COLUMN IF NOT EXISTS instructions       TEXT,
    ADD COLUMN IF NOT EXISTS submission_type    VARCHAR(20)  NOT NULL DEFAULT 'BOTH';

-- ── users ────────────────────────────────────────────────────
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS bio                TEXT,
    ADD COLUMN IF NOT EXISTS profile_image_url  VARCHAR(500),
    ADD COLUMN IF NOT EXISTS organization       VARCHAR(200);

-- ── course_attendance ────────────────────────────────────────
ALTER TABLE course_attendance
    ADD COLUMN IF NOT EXISTS notes              TEXT;

-- ── certificates ─────────────────────────────────────────────
ALTER TABLE certificates
    ADD COLUMN IF NOT EXISTS grade              VARCHAR(30);

-- ── course_materials ─────────────────────────────────────────
ALTER TABLE course_materials
    ADD COLUMN IF NOT EXISTS order_index        INTEGER      NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS is_published       BOOLEAN      NOT NULL DEFAULT TRUE;

-- ── discussion_posts ─────────────────────────────────────────
ALTER TABLE discussion_posts
    ADD COLUMN IF NOT EXISTS edited             BOOLEAN      NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS edited_at          TIMESTAMP;
