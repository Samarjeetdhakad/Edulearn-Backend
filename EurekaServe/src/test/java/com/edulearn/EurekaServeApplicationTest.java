package com.edulearn;

import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

class EurekaServeApplicationTest {

    @Test
    void mainDelegatesToSpringApplicationRun() {
        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            EurekaServeApplication.main(new String[] {"--spring.profiles.active=test"});

            springApplication.verify(
                () -> SpringApplication.run(EurekaServeApplication.class, new String[] {"--spring.profiles.active=test"})
            );
        }
    }
}
