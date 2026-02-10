package com.vamzee.helios;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class HeliosApplication {

	static void main(String[] args) {
		SpringApplication.run(HeliosApplication.class, args);
	}

}
