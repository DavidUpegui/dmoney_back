--liquibase formatted sql

--changeset du:012-add-archived-at
ALTER TABLE category ADD COLUMN archived_at TIMESTAMP WITH TIME ZONE;

ALTER TABLE subcategory ADD COLUMN archived_at TIMESTAMP WITH TIME ZONE;
