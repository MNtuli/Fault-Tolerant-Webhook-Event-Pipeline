package com.system.webhook;

import jakarta.validation.constraints.NotBlank;

import java.time.OffsetDateTime;
import java.util.UUID;

public record WebhookEventResponse(

        @NotBlank UUID id,
        @NotBlank String eventId,
        @NotBlank String targetUrl,
        @NotBlank  WebhookStatus status,
        @NotBlank int attemptCount,
        @NotBlank int maxAttempts,
        @NotBlank OffsetDateTime nextRetryAt,
        @NotBlank String lastError,
        @NotBlank OffsetDateTime createdAt,
        @NotBlank OffsetDateTime updatedAt

){
    public static WebhookEventResponse from(WebhookEvent event){
        return new WebhookEventResponse(
                event.getId(),
                event.getEventId(),
                event.getTargetUrl(),
                event.getStatus(),
                event.getAttemptCount(),
                event.getMaxAttempts(),
                event.getNextRetryAt(),
                event.getLastError(),
                event.getCreatedAt(),
                event.getUpdatedAt()
        );
    }
}
