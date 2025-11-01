package com.IAH.map_micro.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CorsConfigTest {

    @Autowired
    private CorsConfigurationSource corsConfigurationSource;

    @Test
    void testCorsConfigurationSourceIsConfigured() {
        assertNotNull(corsConfigurationSource);
    }

    @Test
    void testCorsConfigurationProperties() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod("GET");
        request.setRequestURI("/api/test");

        CorsConfiguration configuration = corsConfigurationSource.getCorsConfiguration(request);

        assertNotNull(configuration);
        assertTrue(configuration.getAllowedOriginPatterns().contains("*"));
        assertTrue(configuration.getAllowCredentials());

        assertEquals(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"),
                configuration.getAllowedMethods());
        assertEquals(Arrays.asList("*"), configuration.getAllowedHeaders());
    }

    @Test
    void testCorsConfigurationForDifferentPaths() {
        // Probar con diferentes paths
        String[] testPaths = {"/api/users", "/api/data", "/test", "/"};

        for (String path : testPaths) {
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.setMethod("POST");
            request.setRequestURI(path);

            CorsConfiguration configuration = corsConfigurationSource.getCorsConfiguration(request);
            assertNotNull(configuration, "Configuration should not be null for path: " + path);
        }
    }
}