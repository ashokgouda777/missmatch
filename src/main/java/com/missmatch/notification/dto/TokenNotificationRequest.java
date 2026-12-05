package com.missmatch.notification.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record TokenNotificationRequest(
        @NotBlank(message = "token is required")
        String token,

        @NotBlank(message = "title is required")
        String title,

        @NotBlank(message = "body is required")
        String body,

        String channelId,

        Map<String, Object> data
) {
}
