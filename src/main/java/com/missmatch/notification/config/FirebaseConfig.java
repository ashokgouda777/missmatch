package com.missmatch.notification.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.FirebaseMessaging;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class FirebaseConfig {

    private static final Logger log = LoggerFactory.getLogger(FirebaseConfig.class);

    @Value("${app.firebase.service-account-path:firebase-service-account.json}")
    private String serviceAccountPath;

    @Value("${app.firebase.service-account-json:}")
    private String serviceAccountJson;

    @PostConstruct
    public void init() {
        if (!FirebaseApp.getApps().isEmpty()) {
            return;
        }

        try {
            GoogleCredentials credentials = resolveCredentials();
            if (credentials == null) {
                log.warn(
                        "Firebase service account credentials not found (checked FIREBASE_SERVICE_ACCOUNT_JSON and '{}'). "
                        + "Server started, but push APIs will return 503 until credentials are configured.",
                        serviceAccountPath
                );
                return;
            }

            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(credentials)
                    .build();
            FirebaseApp.initializeApp(options);
            log.info("Firebase Admin SDK initialized successfully.");
        } catch (IOException e) {
            log.error("Failed to initialize Firebase Admin SDK: {}", e.getMessage(), e);
        }
    }

    public boolean isInitialized() {
        return !FirebaseApp.getApps().isEmpty();
    }

    public FirebaseMessaging getFirebaseMessaging() {
        if (!isInitialized()) {
            throw new IllegalStateException(
                    "Firebase Admin SDK is not initialized. Provide FIREBASE_SERVICE_ACCOUNT_JSON or firebase-service-account.json."
            );
        }
        return FirebaseMessaging.getInstance();
    }

    private GoogleCredentials resolveCredentials() throws IOException {
        if (serviceAccountJson != null && !serviceAccountJson.isBlank()) {
            try (InputStream stream = new ByteArrayInputStream(
                    serviceAccountJson.getBytes(StandardCharsets.UTF_8))) {
                return GoogleCredentials.fromStream(stream);
            }
        }

        if (serviceAccountPath != null && !serviceAccountPath.isBlank()) {
            Path path = Path.of(serviceAccountPath);
            if (!Files.exists(path)) {
                Path fallbackPath = Path.of("backend", "notification-service", serviceAccountPath);
                if (Files.exists(fallbackPath)) {
                    path = fallbackPath;
                }
            }
            if (Files.exists(path) && Files.isRegularFile(path)) {
                try (InputStream stream = Files.newInputStream(path)) {
                    return GoogleCredentials.fromStream(stream);
                }
            }
        }

        try {
            return GoogleCredentials.getApplicationDefault();
        } catch (IOException ignored) {
            return null;
        }
    }
}
