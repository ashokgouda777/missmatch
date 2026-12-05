package com.missmatch.notification.service;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.missmatch.notification.config.FirebaseConfig;
import com.missmatch.notification.dto.InviteNotificationRequest;
import com.missmatch.notification.dto.NotificationResponse;
import com.missmatch.notification.dto.TokenNotificationRequest;
import com.missmatch.notification.dto.TopicNotificationRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PushNotificationServiceTest {

    @Mock
    private FirebaseConfig firebaseConfig;

    @Mock
    private FirebaseMessaging firebaseMessaging;

    private PushNotificationService service;

    @BeforeEach
    void setUp() {
        service = new PushNotificationService(firebaseConfig);
    }

    @Test
    void normalizesTopicsAndResolvesChannels() {
        assertEquals("invite", PushNotificationService.normalizeTopic("/topics/invite"));
        assertEquals("en_flirt", PushNotificationService.normalizeTopic(" en_flirt "));

        assertEquals("invite", PushNotificationService.resolveChannelId(null, "invite", Map.of()));
        assertEquals("invite", PushNotificationService.resolveChannelId(null, "hi_invite", Map.of()));
        assertEquals("call_channel_id", PushNotificationService.resolveChannelId(null, "en_flirt", Map.of("callId", "c1")));
        assertEquals("miss_match_notifications", PushNotificationService.resolveChannelId(null, "all_users", Map.of()));
        assertEquals("custom_ch", PushNotificationService.resolveChannelId("custom_ch", "invite", Map.of()));
    }

    @Test
    void sendsTopicNotificationViaFirebaseMessaging() throws FirebaseMessagingException {
        when(firebaseConfig.getFirebaseMessaging()).thenReturn(firebaseMessaging);
        when(firebaseMessaging.send(any(Message.class))).thenReturn("projects/just-call-connect/messages/101");

        NotificationResponse response = service.sendToTopic(new TopicNotificationRequest(
                "/topics/en_flirt",
                "Flirt Request",
                "Someone wants to talk!",
                null,
                Map.of("mode", "flirt")
        ));

        assertTrue(response.success());
        assertEquals("projects/just-call-connect/messages/101", response.messageId());
        assertEquals("/topics/en_flirt", response.target());
        assertEquals("miss_match_notifications", response.channelId());
        verify(firebaseMessaging).send(any(Message.class));
    }

    @Test
    void sendsInviteNotificationToInviteTopicAndChannel() throws FirebaseMessagingException {
        when(firebaseConfig.getFirebaseMessaging()).thenReturn(firebaseMessaging);
        when(firebaseMessaging.send(any(Message.class))).thenReturn("projects/just-call-connect/messages/202");

        NotificationResponse response = service.sendInvite(new InviteNotificationRequest(
                null,
                "You are invited!",
                "Join a call now",
                Map.of("sender", "admin")
        ));

        assertTrue(response.success());
        assertEquals("/topics/invite", response.target());
        assertEquals("invite", response.channelId());

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(firebaseMessaging).send(captor.capture());
        assertTrue(captor.getValue() != null);
    }

    @Test
    void sendsTokenNotificationToDevice() throws FirebaseMessagingException {
        when(firebaseConfig.getFirebaseMessaging()).thenReturn(firebaseMessaging);
        when(firebaseMessaging.send(any(Message.class))).thenReturn("projects/just-call-connect/messages/303");

        NotificationResponse response = service.sendToToken(new TokenNotificationRequest(
                "fcm_token_abc",
                "Incoming Call",
                "Tap to answer",
                null,
                Map.of("callId", "call_99")
        ));

        assertTrue(response.success());
        assertEquals("device-token", response.target());
        assertEquals("call_channel_id", response.channelId());
    }
}
