package com.missmatch.notification.controller;

import com.google.firebase.messaging.FirebaseMessagingException;
import com.missmatch.notification.config.FirebaseConfig;
import com.missmatch.notification.dto.InviteNotificationRequest;
import com.missmatch.notification.dto.NotificationResponse;
import com.missmatch.notification.dto.TokenNotificationRequest;
import com.missmatch.notification.dto.TopicNotificationRequest;
import com.missmatch.notification.service.PushNotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
@Tag(name = "Push Notifications", description = "Send Firebase Cloud Messaging notifications to topics, invite channel, and device tokens")
public class NotificationController {

    private final PushNotificationService pushNotificationService;
    private final FirebaseConfig firebaseConfig;

    public NotificationController(
            PushNotificationService pushNotificationService,
            FirebaseConfig firebaseConfig
    ) {
        this.pushNotificationService = pushNotificationService;
        this.firebaseConfig = firebaseConfig;
    }

    @Operation(summary = "Health check", description = "Check service status and whether Firebase Admin SDK is initialized")
    @GetMapping({"/health", "/api/notifications/health"})
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "miss-match-notification-service",
                "firebaseInitialized", firebaseConfig.isInitialized()
        ));
    }

    /**
     * Compatible endpoint used by the Miss Match Flutter client (FcmService.sendTopicNotification).
     */
    @Operation(summary = "Send topic notification", description = "Send an FCM push notification to any topic (e.g. en_flirt, all_users, invite)")
    @PostMapping({"/send-notification", "/api/notifications/topic"})
    public ResponseEntity<NotificationResponse> sendTopicNotification(
            @Valid @RequestBody TopicNotificationRequest request
    ) throws FirebaseMessagingException {
        return ResponseEntity.ok(pushNotificationService.sendToTopic(request));
    }

    /**
     * Convenience API to push notifications to the 'invite' topic and Android 'invite' channel.
     */
    @Operation(summary = "Send invite notification", description = "Send an FCM push notification to the invite topic and Android invite channel")
    @PostMapping("/api/notifications/invite")
    public ResponseEntity<NotificationResponse> sendInviteNotification(
            @Valid @RequestBody InviteNotificationRequest request
    ) throws FirebaseMessagingException {
        return ResponseEntity.ok(pushNotificationService.sendInvite(request));
    }

    /**
     * Send a direct push notification to a single device FCM registration token.
     */
    @Operation(summary = "Send device token notification", description = "Send an FCM push notification directly to a specific device registration token")
    @PostMapping("/api/notifications/token")
    public ResponseEntity<NotificationResponse> sendTokenNotification(
            @Valid @RequestBody TokenNotificationRequest request
    ) throws FirebaseMessagingException {
        return ResponseEntity.ok(pushNotificationService.sendToToken(request));
    }
}
