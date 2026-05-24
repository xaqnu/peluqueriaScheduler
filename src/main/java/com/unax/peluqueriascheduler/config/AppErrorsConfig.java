package com.unax.peluqueriascheduler.config;

import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.errors")
public class AppErrorsConfig {

    private Map<String, ErrorMapping> mappings;

    public Map<String, ErrorMapping> getMappings() {
        return mappings;
    }

    public void setMappings(Map<String, ErrorMapping> mappings) {
        this.mappings = mappings;
    }

    // Record compacto e inmutable. Spring Boot se encarga de rellenarlo solo.
    public record ErrorMapping(String code, int status) {}
}
