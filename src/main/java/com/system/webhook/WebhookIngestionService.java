package com.system.webhook;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WebhookIngestionService {

    private final WebhookSignatureService webhookSignatureService;
    private final WebhookEventRepository repository;

    public WebhookEvent ingest(WebhookIngestRequest request, String signature) {
        if (!webhookSignatureService.verify(request.payload(), signature)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid webhook signature");
        }

        Optional<WebhookEvent> existing = repository.findByEventId(request.eventId());
        if (existing.isPresent()) {
            return existing.get();
        }

        OffsetDateTime now = OffsetDateTime.now();
        WebhookEvent event = new WebhookEvent();
        event.setId(UUID.randomUUID());
        event.setEventId(request.eventId());
        event.setTargetUrl(request.targetUrl());
        event.setPayload(request.payload());
        event.setSignature(signature.toLowerCase(Locale.ROOT));
        event.setStatus(WebhookStatus.PENDING);
        event.setAttemptCount(0);
        event.setMaxAttempts(5);
        event.setNextRetryAt(now);
        event.setCreatedAt(now);
        event.setUpdatedAt(now);

        return repository.save(event);
    }

    public WebhookEvent getByEventId(String eventId) {
        return repository.findByEventId(eventId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Webhook event not found: " + eventId));
    }

    public WebhookEvent replay(String eventId) {
        WebhookEvent event = getByEventId(eventId);
        if (event.getStatus() != WebhookStatus.DEAD_LETTER) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Only DEAD_LETTER events can be replayed");
        }

        OffsetDateTime now = OffsetDateTime.now();
        event.setStatus(WebhookStatus.PENDING);
        event.setAttemptCount(0);
        event.setNextRetryAt(now);
        event.setLastError(null);
        event.setUpdatedAt(now);

        return repository.save(event);
    }
}
