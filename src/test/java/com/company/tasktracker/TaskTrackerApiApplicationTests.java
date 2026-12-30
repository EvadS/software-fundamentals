package com.company.tasktracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class TaskTrackerApiApplicationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void contextLoadsWithLiquibaseSchema() {
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from databasechangelog where id = ? and author = ?",
                Integer.class,
                "001-create-tasks",
                "task-tracker"
        ));
        assertEquals(1, jdbcTemplate.queryForObject(
                "select count(*) from information_schema.tables where table_schema = 'PUBLIC' and table_name = 'TASKS'",
                Integer.class
        ));
    }

}
