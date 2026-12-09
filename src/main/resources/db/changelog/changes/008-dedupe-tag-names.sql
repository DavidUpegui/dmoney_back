--liquibase formatted sql

--changeset du:008-dedupe-tag-names
CREATE TEMP TABLE tag_survivor (
    user_id  UUID NOT NULL,
    name_key VARCHAR(255) NOT NULL,
    keep_id  UUID NOT NULL,
    PRIMARY KEY (user_id, name_key)
);

INSERT INTO tag_survivor (user_id, name_key, keep_id)
SELECT user_id, name_key, CAST(MIN(CAST(id AS VARCHAR)) AS UUID)
FROM tag
GROUP BY user_id, name_key;

UPDATE movement_tags
SET tag_id = (
    SELECT s.keep_id
    FROM tag t
    JOIN tag_survivor s ON s.user_id = t.user_id AND s.name_key = t.name_key
    WHERE t.id = movement_tags.tag_id
)
WHERE tag_id IN (
    SELECT t.id
    FROM tag t
    JOIN tag_survivor s ON s.user_id = t.user_id AND s.name_key = t.name_key
    WHERE t.id <> s.keep_id
)
AND NOT EXISTS (
    SELECT 1
    FROM movement_tags other
    JOIN tag t ON t.id = movement_tags.tag_id
    JOIN tag_survivor s ON s.user_id = t.user_id AND s.name_key = t.name_key
    WHERE other.movement_id = movement_tags.movement_id
      AND other.tag_id = s.keep_id
);

DELETE FROM movement_tags
WHERE tag_id IN (
    SELECT t.id
    FROM tag t
    JOIN tag_survivor s ON s.user_id = t.user_id AND s.name_key = t.name_key
    WHERE t.id <> s.keep_id
);

DELETE FROM tag
WHERE id IN (
    SELECT t.id
    FROM tag t
    JOIN tag_survivor s ON s.user_id = t.user_id AND s.name_key = t.name_key
    WHERE t.id <> s.keep_id
);

DROP TABLE tag_survivor;
