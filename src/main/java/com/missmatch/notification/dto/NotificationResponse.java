package com.missmatch.notification.dto;

import java.time.Instant;

public record NotificationResponse(
        boolean success,
        String messageId,
        String target,
        String channelId,
        Instant sentAt
) {
}
