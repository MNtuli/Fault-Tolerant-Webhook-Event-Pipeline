# Fault-Tolerant Webhook & Event Pipeline

[https://github.com/MNtuli/fault-tolerant-webhook-pipeline/actions/workflows/ci.yml/badge.svg]

A reliable webhook ingestion and delivery service built with **Java 21**, **Spring Boot 3.4.1**, **PostgreSQL 16**, **Flyway**, **Testcontainers**, and **Docker**. It ensures outbound event notifications (such as payment confirmations) are authenticated, deduplicated, retried safely on failure, and never silently lost.

## Why This Exists

External webhook receivers are unreliable—they time out, return `5xx` errors, or experience temporary outages. Sending a single fire-and-forget HTTP `POST` drops critical events, while naive retries flood struggling servers or trigger duplicate processing.

This service solves those problems by acknowledging webhooks quickly, persisting them durably in PostgreSQL, verifying authenticity via `HMAC-SHA256`, and delivering them asynchronously with exponential backoff and dead-letter handling.

## Architecture

```mermaid
flowchart LR
    A["Producer / Caller"] -->|"POST /api/webhooks + HMAC signature"| B["Webhook API"]
    B -->|"1. Verify HMAC-SHA256"| B
    B -->|"2. Deduplicate event_id"| C[("PostgreSQL webhook_events")]
    B -->|"202 Accepted"| A
    D["Scheduled Worker"] -->|"Claim due rows (SKIP LOCKED)"| C
    D -->|"HTTP POST payload"| E["External Receiver"]
    E -->|"2xx OK"| F["DELIVERED"]
    E -->|"5xx / Timeout"| G["Retry w/ Exponential Backoff"]
    G -->|"Max attempts hit"| H["DEAD_LETTER"]
