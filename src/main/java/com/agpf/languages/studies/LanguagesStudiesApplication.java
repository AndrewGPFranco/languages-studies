package com.agpf.languages.studies;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.resilience.annotation.EnableResilientMethods;

import java.util.TimeZone;

@SpringBootApplication
@EnableResilientMethods
@ConfigurationPropertiesScan
public class LanguagesStudiesApplication {

	static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
		SpringApplication.run(LanguagesStudiesApplication.class, args);
	}

}
