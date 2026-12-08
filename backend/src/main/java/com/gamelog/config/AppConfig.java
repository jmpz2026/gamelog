package com.gamelog.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.time.Clock;
import java.util.Arrays;

@Configuration
public class AppConfig {

    /** Reloj inyectable para poder fijar "hoy" en los tests. */
    @Bean
    public Clock reloj() {
        return Clock.systemDefaultZone();
    }

    /** CORS: solo los orígenes de CORS_ORIGINS (frontend de Vercel y localhost). */
    @Bean
    public WebMvcConfigurer cors(@Value("${gamelog.cors-origins}") String origenes) {
        String[] lista = Arrays.stream(origenes.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                        .allowedOrigins(lista)
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
            }
        };
    }
}
