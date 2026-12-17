-- =============================================================
-- V2 — Consolidate TEACHER role into INSTRUCTOR
-- Any existing account with role='TEACHER' is migrated to
-- role='INSTRUCTOR'. TEACHER is no longer a valid role.
-- =============================================================
UPDATE users SET role = 'INSTRUCTOR' WHERE role = 'TEACHER';
