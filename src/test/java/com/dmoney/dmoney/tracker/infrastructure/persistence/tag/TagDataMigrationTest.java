package com.dmoney.dmoney.tracker.infrastructure.persistence.tag;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class TagDataMigrationTest {

    private static final String URL =
            "jdbc:h2:mem:tagmigration;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
    private static final String CHANGES = "src/main/resources/db/changelog/changes/";
    private static final String SURVIVOR = "10000000-0000-0000-0000-000000000001";

    @Test
    void tag14_consolidates_duplicate_names_and_removes_orphan_links() throws Exception {
        try (Connection connection = DriverManager.getConnection(URL, "sa", "");
             Statement statement = connection.createStatement()) {
            for (String file : new String[]{
                    "001-create-category-table.sql",
                    "003-create-tag-table.sql",
                    "004-create-movement-table.sql",
                    "005-create-movement-tags-table.sql"
            }) {
                runScript(statement, CHANGES + file);
            }

            seed(statement);

            for (String file : new String[]{
                    "007-add-tag-name-key.sql",
                    "008-dedupe-tag-names.sql",
                    "009-delete-orphan-movement-tags.sql"
            }) {
                runScript(statement, CHANGES + file);
            }

            assertThat(count(statement, "select count(*) from tag")).isEqualTo(2);
            assertThat(count(statement, "select count(*) from movement_tags")).isEqualTo(3);
            assertThat(count(statement, "select count(*) from movement")).isEqualTo(3);
            assertThat(count(statement,
                    "select count(*) from movement_tags where tag_id = '" + SURVIVOR + "'"))
                    .isEqualTo(3);
            assertThat(count(statement, "select count(*) from tag where name = 'VACATION'")).isZero();
            assertThat(text(statement,
                    "select name_key from tag where id = '" + SURVIVOR + "'"))
                    .isEqualTo("vacation");
        }
    }

    private static void seed(Statement statement) throws SQLException {
        statement.execute("""
                insert into category (id, user_id, name, description, type)
                values ('20000000-0000-0000-0000-000000000001',
                        '90000000-0000-0000-0000-000000000001',
                        'Food', null, 'OUTCOME')
                """);
        statement.execute("""
                insert into tag (id, user_id, name, description) values
                ('10000000-0000-0000-0000-000000000001',
                 '90000000-0000-0000-0000-000000000001', 'Vacation', ''),
                ('10000000-0000-0000-0000-000000000002',
                 '90000000-0000-0000-0000-000000000001', 'VACATION', ''),
                ('10000000-0000-0000-0000-000000000003',
                 '90000000-0000-0000-0000-000000000001', 'Work', '')
                """);
        statement.execute("""
                insert into movement (id, user_id, cat_id, subcat_id, amount, type, description, date)
                values
                ('30000000-0000-0000-0000-000000000001',
                 '90000000-0000-0000-0000-000000000001',
                 '20000000-0000-0000-0000-000000000001',
                 '40000000-0000-0000-0000-000000000001', 10, 'OUTCOME', 'One', '2026-10-08'),
                ('30000000-0000-0000-0000-000000000002',
                 '90000000-0000-0000-0000-000000000001',
                 '20000000-0000-0000-0000-000000000001',
                 '40000000-0000-0000-0000-000000000001', 20, 'OUTCOME', 'Two', '2026-10-09'),
                ('30000000-0000-0000-0000-000000000003',
                 '90000000-0000-0000-0000-000000000001',
                 '20000000-0000-0000-0000-000000000001',
                 '40000000-0000-0000-0000-000000000001', 30, 'OUTCOME', 'Three', '2026-10-10')
                """);
        statement.execute("""
                insert into movement_tags (movement_id, tag_id) values
                ('30000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000001'),
                ('30000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000002'),
                ('30000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000001'),
                ('30000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000002'),
                ('30000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000099')
                """);
    }

    private static void runScript(Statement statement, String file) throws Exception {
        String sql = Files.readString(Path.of(file))
                .lines()
                .filter(line -> !line.trim().startsWith("--"))
                .collect(Collectors.joining("\n"));

        for (String part : sql.split(";")) {
            if (!part.trim().isEmpty()) {
                statement.execute(part.trim());
            }
        }
    }

    private static int count(Statement statement, String sql) throws SQLException {
        try (ResultSet result = statement.executeQuery(sql)) {
            result.next();
            return result.getInt(1);
        }
    }

    private static String text(Statement statement, String sql) throws SQLException {
        try (ResultSet result = statement.executeQuery(sql)) {
            result.next();
            return result.getString(1);
        }
    }
}
