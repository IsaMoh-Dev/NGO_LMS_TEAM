-- =============================================================
-- V5 — In-app notifications
--
-- One row per notification delivered to one user.
-- type values: ASSIGNMENT_DEADLINE, SUBMISSION_GRADED,
--              ASSIGNMENT_SUBMITTED, CERTIFICATE_ISSUED,
--              MATERIAL_UPLOADED, ENROLLED
-- =============================================================

CREATE TABLE IF NOT EXISTS notifications (
    id          BIGSERIAL       PRIMARY KEY,
    user_id     BIGINT          NOT NULL REFERENCES users(id),
    type        VARCHAR(50)     NOT NULL,
    title       VARCHAR(300)    NOT NULL,
    message     TEXT            NOT NULL,
    -- Optional link to the resource that triggered the notification.
    link        VARCHAR(500),
    read        BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP,
    updated_at  TIMESTAMP
);

-- Index for the most common query: all unread notifications for one user.
CREATE INDEX IF NOT EXISTS idx_notifications_user_read
    ON notifications (user_id, read);
