package com.dmoney.dmoney.tracker.infrastructure.persistence.tag;

import com.dmoney.dmoney.shared.domain.exceptions.ResourceAlreadyExistsException;
import com.dmoney.dmoney.shared.domain.models.UserId;
import com.dmoney.dmoney.tracker.domain.tag.model.Tag;
import com.dmoney.dmoney.tracker.domain.tag.model.TagDescription;
import com.dmoney.dmoney.tracker.domain.tag.model.TagName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:migration;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.liquibase.enabled=true",
        "spring.liquibase.changelog=classpath:db/changelog/db.changelog-master.xml",
        "spring.liquibase.contexts=test"
})
@Transactional
class TagSchemaConstraintTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private TagRepositoryAdapter tags;

    @Test
    void tag12_deleting_a_tag_keeps_the_movement_and_removes_the_link() {
        UUID userId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        UUID subcategoryId = UUID.randomUUID();
        UUID movementId = UUID.randomUUID();
        UUID tagId = UUID.randomUUID();

        jdbc.update("""
                insert into category (id, user_id, name, description, type)
                values (?, ?, ?, ?, ?)
                """, categoryId, userId, "Food", null, "OUTCOME");
        jdbc.update("""
                insert into subcategory (id, name, description, category_id)
                values (?, ?, ?, ?)
                """, subcategoryId, "Groceries", null, categoryId);
        jdbc.update("""
                insert into movement (id, user_id, cat_id, subcat_id, amount, type, description, date)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                """, movementId, userId, categoryId, subcategoryId,
                new BigDecimal("12.50"), "OUTCOME", "Lunch", LocalDate.of(2026, 10, 8));
        jdbc.update("""
                insert into tag (id, user_id, name, name_key, description)
                values (?, ?, ?, ?, ?)
                """, tagId, userId, "Vacation", "vacation", "");
        jdbc.update("insert into movement_tags (movement_id, tag_id) values (?, ?)",
                movementId, tagId);

        jdbc.update("delete from tag where id = ?", tagId);

        assertThat(jdbc.queryForObject("select count(*) from movement_tags", Integer.class)).isZero();
        assertThat(jdbc.queryForObject(
                "select count(*) from movement where id = ?", Integer.class, movementId
        )).isEqualTo(1);
    }

    @Test
    void tag13_rejects_duplicate_names_through_the_liquibase_index() {
        UserId userId = UserId.newId();

        tags.save(Tag.create(userId, TagName.from("Vacation"), TagDescription.fromNullable(null)));

        assertThatThrownBy(() -> tags.save(
                Tag.create(userId, TagName.from("vacation"), TagDescription.fromNullable(null))
        )).isInstanceOf(ResourceAlreadyExistsException.class);
    }
}
