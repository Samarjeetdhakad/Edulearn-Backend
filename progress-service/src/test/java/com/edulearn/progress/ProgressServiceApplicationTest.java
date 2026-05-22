package com.edulearn.progress;

import static org.mockito.Mockito.mockStatic;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

class ProgressServiceApplicationTest {

	@Test
	void mainDelegatesToSpringApplicationRun() {
		try (MockedStatic<SpringApplication> springApplication = mockStatic(SpringApplication.class)) {
			ProgressServiceApplication.main(new String[] { "--spring.profiles.active=test" });

			springApplication.verify(() -> SpringApplication.run(ProgressServiceApplication.class,
					new String[] { "--spring.profiles.active=test" }));
		}

	}
}
