package com.system.webhook;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebhookDeliveryWorker {

    private static final int BATCH_SIZE = 10;

    private final WebhookEventRepository repository;
    private final RestClient restClient = RestClient.create();

    @Scheduled(fixedDelay = 2000)
    @Transactional
    public void processDueEvents() {
        List<WebhookEvent> dueEvents = repository.claimDueEvents(OffsetDateTime.now(), BATCH_SIZE);
        for (WebhookEvent event : dueEvents) {
            deliver(event);
        }
    }

    void deliver(WebhookEvent event) {
        int attempt = event.getAttemptCount() + 1;
        OffsetDateTime now = OffsetDateTime.now();
        event.setAttemptCount(attempt);
        event.setStatus(WebhookStatus.PROCESSING);
        event.setUpdatedAt(now);

        try {
            restClient.post()
                    .uri(event.getTargetUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Webhook-Signature", event.getSignature())
                    .body(event.getPayload())
                    .retrieve()
                    .toBodilessEntity();

            event.setStatus(WebhookStatus.DELIVERED);
            event.setLastError(null);
            event.setUpdatedAt(OffsetDateTime.now());
            log.info("Webhook {} delivered on attempt {}", event.getEventId(), attempt);
        } catch (Exception ex) {
            OffsetDateTime failedAt = OffsetDateTime.now();
            event.setLastError(ex.getMessage());
            event.setUpdatedAt(failedAt);

            if (attempt >= event.getMaxAttempts()) {
                event.setStatus(WebhookStatus.DEAD_LETTER);
                log.warn("Webhook {} moved to DEAD_LETTER after {} attempts: {}",
                        event.getEventId(), attempt, ex.getMessage());
            } else {
                long delaySeconds = 1L << attempt; // 2s, 4s, 8s, 16s...
                event.setNextRetryAt(failedAt.plusSeconds(delaySeconds));
                event.setStatus(WebhookStatus.PENDING);
                log.info("Webhook {} failed attempt {} — retrying in {}s",
                        event.getEventId(), attempt, delaySeconds);
            }
        }

        repository.save(event);
    }
}