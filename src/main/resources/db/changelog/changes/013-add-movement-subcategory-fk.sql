--liquibase formatted sql

--changeset du:013-add-movement-subcategory-fk
--preconditions onFail:HALT onError:HALT
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM movement m LEFT JOIN subcategory s ON s.id = m.subcat_id WHERE s.id IS NULL
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM movement m JOIN subcategory s ON s.id = m.subcat_id WHERE s.category_id <> m.cat_id

ALTER TABLE subcategory ADD CONSTRAINT uq_subcategory_category_id UNIQUE (category_id, id);

CREATE INDEX idx_movement_category_subcategory ON movement (cat_id, subcat_id);

ALTER TABLE movement
    ADD CONSTRAINT fk_movement_category_subcategory
    FOREIGN KEY (cat_id, subcat_id) REFERENCES subcategory(category_id, id) ON DELETE RESTRICT;
