package com.system.webhook;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "webhook_events")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WebhookEvent {

    @Id
    private UUID id;


    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private WebhookStatus status;

    @Column(name = "event_id",nullable = false,length = 128,unique = true)
    private String eventId;

    @Column(name = "target_url",nullable = false,columnDefinition = "TEXT")
    private String targetUrl;

    @Column(name = "payload", nullable = false,columnDefinition = "TEXT")
    private String payload;

    @Column(name = "signature",nullable = false,length = 64)
    private String signature;

    @Column(name = "attempt_count",nullable = false)
    private int attemptCount;

    @Column(name = "max_attempts",nullable = false)
    private int maxAttempts;

    @Column(name = "next_retry_at",nullable = false)
    private OffsetDateTime nextRetryAt;

    @Column(name = "last_error",columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "created_at",nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at",nullable = false)
    private OffsetDateTime updatedAt;
}
