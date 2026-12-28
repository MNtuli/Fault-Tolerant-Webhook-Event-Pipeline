package com.system.webhook;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks")
@RequiredArgsConstructor
public class WebhookController {

    private final WebhookIngestionService ingestionService;

    @PostMapping
    public ResponseEntity<WebhookEventResponse> ingest(
            @RequestHeader("X-Webhook-Signature") String signature,
            @Valid @RequestBody WebhookIngestRequest request
    ) {
        WebhookEvent event = ingestionService.ingest(request, signature);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(WebhookEventResponse.from(event));
    }

    @GetMapping("/{eventId}")
    public WebhookEventResponse getByEventId(@PathVariable String eventId) {
        return WebhookEventResponse.from(ingestionService.getByEventId(eventId));
    }

    @PostMapping("/{eventId}/replay")
    public WebhookEventResponse replay(@PathVariable String eventId) {
        return WebhookEventResponse.from(ingestionService.replay(eventId));
    }
}