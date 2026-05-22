package com.edulearn.payment;

import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

class PaymentServiceApplicationTest {

    @Test
    void mainDelegatesToSpringApplicationRun() {
        try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
            PaymentServiceApplication.main(new String[] {"--spring.profiles.active=test"});

            springApplication.verify(
                () -> SpringApplication.run(PaymentServiceApplication.class, new String[] {"--spring.profiles.active=test"})
            );
        }
    }
}
