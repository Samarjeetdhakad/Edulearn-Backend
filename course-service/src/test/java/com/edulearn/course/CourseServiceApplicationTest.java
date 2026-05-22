package com.edulearn.course;

import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

class CourseServiceApplicationTest {

    @Test
    void mainDelegatesToSpringApplicationRun() {
        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            CourseServiceApplication.main(new String[] {"--spring.profiles.active=test"});

            springApplication.verify(
                () -> SpringApplication.run(CourseServiceApplication.class, new String[] {"--spring.profiles.active=test"})
            );
        }
    }
}
