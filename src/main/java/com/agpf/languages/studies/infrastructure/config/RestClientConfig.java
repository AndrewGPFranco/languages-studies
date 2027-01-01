package com.agpf.languages.studies.infrastructure.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Bean
    @Qualifier("restClientGemini")
    public RestClient restClientGemini() {
        return RestClient.builder().requestFactory(createRequestFactory()).build();
    }

    @Bean
    @Qualifier("restClientOllama")
    public RestClient restClientOllama() {
        return RestClient.builder().requestFactory(createRequestFactory()).build();
    }

    private JdkClientHttpRequestFactory createRequestFactory() {
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory();
        // Pensar melhor pois se for algo em tempo real, com o free tier não é tão rápido.
        factory.setReadTimeout(Duration.ofSeconds(60));
        return factory;
    }
}
