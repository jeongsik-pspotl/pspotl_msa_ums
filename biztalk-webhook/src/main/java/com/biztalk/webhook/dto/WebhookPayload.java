package com.biztalk.webhook.dto;

import com.biztalk.core.domain.ChannelType;

public record WebhookPayload(
    String messageId,
    ChannelType channel,
    String status,
    String errorCode,
    String errorMessage
) {}
