package com.agpf.languages.studies;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class LanguagesStudiesApplication {

	static void main(String[] args) {
		SpringApplication.run(LanguagesStudiesApplication.class, args);
	}

}
