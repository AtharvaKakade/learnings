package com.fusion.Configuration;



import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "allowed")
public class CorsConfiguration {
    private List<String> cors;

    public List<String> getCors() {
        return cors;
    }

    public void setCors(List<String> cors) {
        this.cors = cors;
    }
}

