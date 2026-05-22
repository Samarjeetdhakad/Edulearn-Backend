package com.edulearn.gateway;

import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

class GatewayApplicationTest {

    @Test
    void mainDelegatesToSpringApplicationRun() {
        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            GatewayApplication.main(new String[] {"--spring.profiles.active=test"});

            springApplication.verify(
                () -> SpringApplication.run(GatewayApplication.class, new String[] {"--spring.profiles.active=test"})
            );
        }
    }
}
