package com.missmatch.notification.controller;

import com.missmatch.notification.config.FirebaseConfig;
import com.missmatch.notification.dto.NotificationResponse;
import com.missmatch.notification.service.PushNotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PushNotificationService pushNotificationService;

    @MockitoBean
    private FirebaseConfig firebaseConfig;

    @Test
    void healthEndpointReportsStatus() throws Exception {
        when(firebaseConfig.isInitialized()).thenReturn(true);

        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.firebaseInitialized").value(true));
    }

    @Test
    void sendNotificationEndpointWorksForFlutterClient() throws Exception {
        when(pushNotificationService.sendToTopic(any())).thenReturn(
                new NotificationResponse(true, "msg-1", "/topics/en_flirt", "miss_match_notifications", Instant.now())
        );

        mockMvc.perform(post("/send-notification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "topic": "en_flirt",
                                  "title": "Flirt Match",
                                  "body": "Join now",
                                  "data": { "mode": "flirt" }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.messageId").value("msg-1"))
                .andExpect(jsonPath("$.target").value("/topics/en_flirt"));
    }

    @Test
    void sendInviteEndpointUsesInviteChannel() throws Exception {
        when(pushNotificationService.sendInvite(any())).thenReturn(
                new NotificationResponse(true, "msg-2", "/topics/invite", "invite", Instant.now())
        );

        mockMvc.perform(post("/api/notifications/invite")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Invite",
                                  "body": "You have an invite"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.channelId").value("invite"))
                .andExpect(jsonPath("$.target").value("/topics/invite"));
    }

    @Test
    void sendTokenEndpointValidatesInputAndSends() throws Exception {
        when(pushNotificationService.sendToToken(any())).thenReturn(
                new NotificationResponse(true, "msg-3", "device-token", "call_channel_id", Instant.now())
        );

        mockMvc.perform(post("/api/notifications/token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "token": "device-fcm-token",
                                  "title": "Incoming Call",
                                  "body": "Tap to answer",
                                  "data": { "callId": "call-1" }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.channelId").value("call_channel_id"));
    }

    @Test
    void returnsBadRequestWhenRequiredFieldsAreMissing() throws Exception {
        mockMvc.perform(post("/api/notifications/invite")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.details.title").exists())
                .andExpect(jsonPath("$.details.body").exists());
    }

    @Test
    void returnsServiceUnavailableWhenFirebaseNotInitialized() throws Exception {
        when(pushNotificationService.sendInvite(any()))
                .thenThrow(new IllegalStateException("Firebase Admin SDK is not initialized."));

        mockMvc.perform(post("/api/notifications/invite")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Invite",
                                  "body": "Test"
                                }
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.success").value(false));
    }
}
