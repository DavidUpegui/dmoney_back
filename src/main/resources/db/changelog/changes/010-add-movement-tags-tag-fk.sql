--liquibase formatted sql

--changeset du:010-add-movement-tags-tag-fk
ALTER TABLE movement_tags
    ADD CONSTRAINT fk_movement_tags_tag
    FOREIGN KEY (tag_id) REFERENCES tag(id) ON DELETE CASCADE;
