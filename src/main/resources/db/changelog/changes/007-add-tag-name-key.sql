--liquibase formatted sql

--changeset du:007-add-tag-name-key
ALTER TABLE tag ADD COLUMN name_key VARCHAR(255);

UPDATE tag SET name_key = LOWER(name) WHERE name_key IS NULL;
