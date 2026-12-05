package com.missmatch.notification.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Map;

public record InviteNotificationRequest(
        String topic,

        @NotBlank(message = "title is required")
        String title,

        @NotBlank(message = "body is required")
        String body,

        Map<String, Object> data
) {
}
