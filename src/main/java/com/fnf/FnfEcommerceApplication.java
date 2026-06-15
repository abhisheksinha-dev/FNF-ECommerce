package com.fnf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class FnfEcommerceApplication {

	public static void main(String[] args) {
		SpringApplication.run(FnfEcommerceApplication.class, args);
	}

}
