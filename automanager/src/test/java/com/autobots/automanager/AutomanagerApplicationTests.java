package com.autobots.automanager;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
		"jwt.secret=segredo-de-teste-da-suite-automatizada-sem-uso-real-0123456789abcdefghijklmnopqrstuvwxyz",
		"jwt.expiration=600000",
		"spring.datasource.url=jdbc:h2:mem:automanager;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.datasource.username=sa",
		"spring.datasource.password=" })
class AutomanagerApplicationTests {
	
	@Test
	void contextLoads() {
	
	}

}
