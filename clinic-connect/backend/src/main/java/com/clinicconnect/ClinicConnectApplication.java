package com.clinicconnect;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ClinicConnectApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClinicConnectApplication.class, args);
		System.out.println("\n=======================================================");
		System.out.println("   ClinicConnect Backend is running successfully!   ");
		System.out.println("   API Endpoint: http://localhost:8080/api              ");
		System.out.println("   H2 Console:   http://localhost:8080/h2-console       ");
		System.out.println("=======================================================\n");
	}
}
