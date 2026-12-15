package com.esignflow.signature_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class SignatureServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(SignatureServiceApplication.class, args);
	}

}
