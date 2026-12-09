package com.dmoney.dmoney.tracker.infrastructure.persistence.category;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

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
class CategorySchemaConstraintTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void cat28_rejects_a_movement_whose_subcategory_belongs_to_another_category() {
        UUID userId = UUID.randomUUID();
        UUID sourceCategory = insertCategory(userId, "Food", "OUTCOME");
        UUID otherCategory = insertCategory(userId, "Salary", "INCOME");
        UUID subcategory = insertSubcategory(sourceCategory, "Groceries");

        assertThatThrownBy(() -> insertMovement(
                userId, otherCategory, subcategory, "Lunch"
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void cat28_restricts_deleting_a_referenced_subcategory() {
        UUID userId = UUID.randomUUID();
        UUID category = insertCategory(userId, "Food", "OUTCOME");
        UUID subcategory = insertSubcategory(category, "Groceries");
        insertMovement(userId, category, subcategory, "Lunch");

        assertThatThrownBy(() -> jdbc.update(
                "delete from subcategory where id = ?", subcategory
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    private UUID insertCategory(UUID userId, String name, String type) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                insert into category (id, user_id, name, description, type)
                values (?, ?, ?, ?, ?)
                """, id, userId, name, null, type);
        return id;
    }

    private UUID insertSubcategory(UUID categoryId, String name) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
                insert into subcategory (id, name, description, category_id)
                values (?, ?, ?, ?)
                """, id, name, null, categoryId);
        return id;
    }

    private void insertMovement(UUID userId, UUID categoryId, UUID subcategoryId, String description) {
        jdbc.update("""
                insert into movement (id, user_id, cat_id, subcat_id, amount, type, description, date)
                values (?, ?, ?, ?, ?, ?, ?, ?)
                """, UUID.randomUUID(), userId, categoryId, subcategoryId,
                new BigDecimal("12.50"), "OUTCOME", description, LocalDate.of(2026, 10, 8));
    }
}
