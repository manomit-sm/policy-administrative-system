package com.ipas.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class IPasBackendApplication {
	public static void main(String[] args) {
		SpringApplication.run(IPasBackendApplication.class, args);
	}
}
