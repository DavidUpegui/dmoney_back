--liquibase formatted sql

--changeset du:106-backfill-test-tag-name-key context:dev
UPDATE tag SET name_key = LOWER(name) WHERE name_key IS NULL;
