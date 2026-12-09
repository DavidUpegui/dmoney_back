--liquibase formatted sql

--changeset du:011-add-tag-name-unique-index
CREATE UNIQUE INDEX uq_tag_user_name_key ON tag (user_id, name_key);
