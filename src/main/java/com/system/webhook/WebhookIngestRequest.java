package com.system.webhook;

import jakarta.validation.constraints.NotBlank;

public record WebhookIngestRequest(
        @NotBlank String eventId,
        @NotBlank String targetUrl,
        @NotBlank String payload
) { }
