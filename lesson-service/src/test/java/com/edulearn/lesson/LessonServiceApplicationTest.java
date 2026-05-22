package com.edulearn.lesson;

import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.doThrow;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mock;

class LessonServiceApplicationTest {

    @Test
    void mainDelegatesToSpringApplicationRun() {
        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            LessonServiceApplication.main(new String[] {"--spring.profiles.active=test"});

            springApplication.verify(
                () -> SpringApplication.run(LessonServiceApplication.class, new String[] {"--spring.profiles.active=test"})
            );
        }
    }

    @Test
    void initDbExecutesBothAlterStatementsWhenDatabaseAcceptsThem() throws Exception {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        CommandLineRunner runner = new LessonServiceApplication().initDb(jdbcTemplate);

        runner.run();

        verify(jdbcTemplate).execute("ALTER TABLE lessons MODIFY content_url LONGTEXT");
        verify(jdbcTemplate).execute("ALTER TABLE resources MODIFY file_url LONGTEXT");
    }

    @Test
    void initDbSwallowsSchemaAlterFailures() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        doThrow(new RuntimeException("already altered"))
            .when(jdbcTemplate).execute("ALTER TABLE lessons MODIFY content_url LONGTEXT");
        doThrow(new RuntimeException("already altered"))
            .when(jdbcTemplate).execute("ALTER TABLE resources MODIFY file_url LONGTEXT");
        CommandLineRunner runner = new LessonServiceApplication().initDb(jdbcTemplate);

        assertDoesNotThrow(() -> runner.run());
    }
}
