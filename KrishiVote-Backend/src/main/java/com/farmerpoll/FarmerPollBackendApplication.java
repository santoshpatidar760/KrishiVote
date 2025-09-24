package com.farmerpoll;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableJpaAuditing
@EnableCaching
@EnableAsync
@EnableScheduling
@EnableTransactionManagement
@EnableConfigurationProperties

public class FarmerPollBackendApplication {

	public static void main(String[] args) {

		SpringApplication.run(FarmerPollBackendApplication.class, args);
		System.out.println("Jay Shree Ganesh");
		System.out.println("Jay Shree Ram");
		System.out.println("🚀 Farmer Poll Application Started Successfully!");
		System.out.println("📚 API Documentation: http://localhost:8080/swagger-ui.html");
		System.out.println("❤️ Health Check: http://localhost:8080/api/health");
	}
	}


