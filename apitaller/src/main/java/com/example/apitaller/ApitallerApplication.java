package com.example.apitaller;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication

@EnableJpaAuditing
public class ApitallerApplication {

	public static void main(String[] args) {
		SpringApplication.run(ApitallerApplication.class, args);
	}

}
