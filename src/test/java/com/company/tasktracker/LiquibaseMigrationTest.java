package com.company.tasktracker;

import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LiquibaseMigrationTest {

    @Test
    void createsRollsBackAndRecreatesTaskTable() throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:migration-test", "sa", "")) {
            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));
            try (Liquibase liquibase = new Liquibase(
                    "db/changelog/db.changelog-master.yaml", new ClassLoaderResourceAccessor(), database
            )) {
                liquibase.update(new Contexts(), new LabelExpression());
                assertTaskSchema(connection);

                liquibase.rollback(1, new Contexts(), new LabelExpression());
                assertTaskSchemaAfterLatestRollback(connection);

                liquibase.rollback(1, new Contexts(), new LabelExpression());
                assertFalse(tableExists(connection, "TASKS"));

                liquibase.update(new Contexts(), new LabelExpression());
                assertTaskSchema(connection);
            }
        }
    }

    private void assertTaskSchema(Connection connection) throws Exception {
        assertTrue(tableExists(connection, "TASKS"));
        Map<String, Column> columns = new HashMap<>();
        try (ResultSet result = connection.getMetaData().getColumns(null, "PUBLIC", "TASKS", null)) {
            while (result.next()) {
                columns.put(result.getString("COLUMN_NAME"), new Column(
                        result.getInt("DATA_TYPE"),
                        result.getInt("COLUMN_SIZE"),
                        result.getInt("NULLABLE") == DatabaseMetaData.columnNullable
                ));
            }
        }
        assertEquals(8, columns.size());
        assertEquals(new Column(Types.VARCHAR, 36, false), columns.get("ID"));
        assertEquals(new Column(Types.VARCHAR, 100, false), columns.get("TITLE"));
        assertEquals(new Column(Types.VARCHAR, 500, true), columns.get("DESCRIPTION"));
        assertEquals(Types.BOOLEAN, columns.get("COMPLETED").type());
        assertFalse(columns.get("COMPLETED").nullable());
        assertEquals(new Column(Types.DATE, 10, true), columns.get("DUE_DATE"));
        assertEquals(new Column(Types.DATE, 10, true), columns.get("COMPLETED_DATE"));
        assertEquals(Types.TIMESTAMP_WITH_TIMEZONE, columns.get("CREATED_AT").type());
        assertFalse(columns.get("CREATED_AT").nullable());
        assertEquals(Types.TIMESTAMP_WITH_TIMEZONE, columns.get("UPDATED_AT").type());
        assertFalse(columns.get("UPDATED_AT").nullable());

        try (ResultSet result = connection.getMetaData().getPrimaryKeys(null, "PUBLIC", "TASKS")) {
            assertTrue(result.next());
            assertEquals("ID", result.getString("COLUMN_NAME"));
            assertFalse(result.next());
        }
    }

    private boolean tableExists(Connection connection, String tableName) throws Exception {
        try (ResultSet result = connection.getMetaData().getTables(null, "PUBLIC", tableName, new String[]{"BASE TABLE"})) {
            return result.next();
        }
    }

    private void assertTaskSchemaAfterLatestRollback(Connection connection) throws Exception {
        assertTrue(tableExists(connection, "TASKS"));
        Map<String, Column> columns = new HashMap<>();
        try (ResultSet result = connection.getMetaData().getColumns(null, "PUBLIC", "TASKS", null)) {
            while (result.next()) {
                columns.put(result.getString("COLUMN_NAME"), new Column(
                        result.getInt("DATA_TYPE"),
                        result.getInt("COLUMN_SIZE"),
                        result.getInt("NULLABLE") == DatabaseMetaData.columnNullable
                ));
            }
        }
        assertEquals(6, columns.size());
        assertFalse(columns.containsKey("DUE_DATE"));
        assertFalse(columns.containsKey("COMPLETED_DATE"));
    }

    private record Column(int type, int size, boolean nullable) {
    }
}
