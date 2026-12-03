package com.nexhr;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class NexhrApplicationTests {
    @Autowired JdbcTemplate database;

    @Test
    void migratedDatabasePersistsDepartment() {
        Long id = database.queryForObject(
            "insert into departments(name) values (?) returning id", Long.class, "Integration test");
        assertEquals("Integration test", database.queryForObject(
            "select name from departments where id = ?", String.class, id));
    }
}
