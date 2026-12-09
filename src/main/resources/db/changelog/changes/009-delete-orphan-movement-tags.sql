--liquibase formatted sql

--changeset du:009-delete-orphan-movement-tags
DELETE FROM movement_tags
WHERE NOT EXISTS (
    SELECT 1 FROM tag WHERE tag.id = movement_tags.tag_id
);
