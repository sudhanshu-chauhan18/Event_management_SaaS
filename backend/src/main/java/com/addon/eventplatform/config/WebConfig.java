package com.addon.eventplatform.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Web-layer configuration:
 *  - CORS so the React dev server (http://localhost:5173) can call the API.
 *  - A static resource handler that exposes locally-stored uploads
 *    (logos, banners, images) under the public /uploads/** URL path.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String frontendUrl;
    private final String storageLocation;

    public WebConfig(@Value("${app.frontend-url}") String frontendUrl,
                     @Value("${app.storage.location}") String storageLocation) {
        this.frontendUrl = frontendUrl;
        this.storageLocation = storageLocation;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(frontendUrl)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("Content-Disposition")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Absolute path to the uploads directory on disk.
        Path uploadDir = Paths.get(storageLocation).toAbsolutePath().normalize();
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir + "/");
    }
}
