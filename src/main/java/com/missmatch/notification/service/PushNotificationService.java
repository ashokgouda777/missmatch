package com.missmatch.notification.service;

import com.google.firebase.messaging.AndroidConfig;
import com.google.firebase.messaging.AndroidNotification;
import com.google.firebase.messaging.ApnsConfig;
import com.google.firebase.messaging.Aps;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.missmatch.notification.config.FirebaseConfig;
import com.missmatch.notification.dto.InviteNotificationRequest;
import com.missmatch.notification.dto.NotificationResponse;
import com.missmatch.notification.dto.TokenNotificationRequest;
import com.missmatch.notification.dto.TopicNotificationRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class PushNotificationService {

    public static final String DEFAULT_CHANNEL_ID = "miss_match_notifications";
    public static final String INVITE_CHANNEL_ID = "invite";
    public static final String CALL_CHANNEL_ID = "call_channel_id";
    public static final String DEFAULT_INVITE_TOPIC = "invite";

    private final FirebaseConfig firebaseConfig;

    public PushNotificationService(FirebaseConfig firebaseConfig) {
        this.firebaseConfig = firebaseConfig;
    }

    public NotificationResponse sendToTopic(TopicNotificationRequest request)
            throws FirebaseMessagingException {
        String topic = normalizeTopic(request.topic());
        Map<String, String> payloadData = stringifyData(request.data());
        String channelId = resolveChannelId(request.channelId(), topic, payloadData);

        Message message = buildMessageBase(request.title(), request.body(), channelId, payloadData)
                .setTopic(topic)
                .build();

        String messageId = firebaseConfig.getFirebaseMessaging().send(message);
        return new NotificationResponse(true, messageId, "/topics/" + topic, channelId, Instant.now());
    }

    public NotificationResponse sendInvite(InviteNotificationRequest request)
            throws FirebaseMessagingException {
        String topic = (request.topic() == null || request.topic().isBlank())
                ? DEFAULT_INVITE_TOPIC
                : normalizeTopic(request.topic());

        Map<String, Object> mergedData = new HashMap<>();
        if (request.data() != null) {
            mergedData.putAll(request.data());
        }
        mergedData.putIfAbsent("type", "invite");
        mergedData.putIfAbsent("channel", INVITE_CHANNEL_ID);

        return sendToTopic(new TopicNotificationRequest(
                topic,
                request.title(),
                request.body(),
                INVITE_CHANNEL_ID,
                mergedData
        ));
    }

    public NotificationResponse sendToToken(TokenNotificationRequest request)
            throws FirebaseMessagingException {
        Map<String, String> payloadData = stringifyData(request.data());
        String channelId = resolveChannelId(request.channelId(), null, payloadData);

        Message message = buildMessageBase(request.title(), request.body(), channelId, payloadData)
                .setToken(request.token().trim())
                .build();

        String messageId = firebaseConfig.getFirebaseMessaging().send(message);
        return new NotificationResponse(true, messageId, "device-token", channelId, Instant.now());
    }

    public static String normalizeTopic(String rawTopic) {
        String trimmed = rawTopic.trim();
        if (trimmed.startsWith("/topics/")) {
            return trimmed.substring("/topics/".length());
        }
        return trimmed;
    }

    public static String resolveChannelId(
            String requestedChannelId,
            String topic,
            Map<String, String> data
    ) {
        if (requestedChannelId != null && !requestedChannelId.isBlank()) {
            return requestedChannelId.trim();
        }
        String callId = data.get("callId");
        if (callId != null && !callId.isBlank()) {
            return CALL_CHANNEL_ID;
        }
        if (INVITE_CHANNEL_ID.equals(topic)
                || (topic != null && topic.endsWith("_" + INVITE_CHANNEL_ID))
                || "invite".equals(data.get("type"))
                || INVITE_CHANNEL_ID.equals(data.get("channel"))) {
            return INVITE_CHANNEL_ID;
        }
        return DEFAULT_CHANNEL_ID;
    }

    public static Map<String, String> stringifyData(Map<String, Object> rawData) {
        Map<String, String> result = new HashMap<>();
        if (rawData != null) {
            for (Map.Entry<String, Object> entry : rawData.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null) {
                    result.put(entry.getKey(), String.valueOf(entry.getValue()));
                }
            }
        }
        result.putIfAbsent("click_action", "FLUTTER_NOTIFICATION_CLICK");
        return result;
    }

    private Message.Builder buildMessageBase(
            String title,
            String body,
            String channelId,
            Map<String, String> data
    ) {
        return Message.builder()
                .setNotification(Notification.builder()
                        .setTitle(title)
                        .setBody(body)
                        .build())
                .putAllData(data)
                .setAndroidConfig(AndroidConfig.builder()
                        .setPriority(AndroidConfig.Priority.HIGH)
                        .setNotification(AndroidNotification.builder()
                                .setChannelId(channelId)
                                .setSound("default")
                                .build())
                        .build())
                .setApnsConfig(ApnsConfig.builder()
                        .setAps(Aps.builder()
                                .setSound("default")
                                .build())
                        .build());
    }
}
