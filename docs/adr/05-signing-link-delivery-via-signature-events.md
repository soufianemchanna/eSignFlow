## Decision

1. document-service keeps publishing `DOCUMENT_SENT_FOR_SIGNATURE` on `document.events`, one message per signer. The payload also carries `signerName`, `documentTitle` and `ownerName`.
2. signature-service consumes it, issues a random token (256 bits), stores only its hash plus a snapshot of the signer and document data, and publishes `SIGNING_LINK_CREATED` on `signature.events`. That event carries the signing URL.
3. notification-service consumes `SIGNING_LINK_CREATED` and sends the "please sign" email. It no longer reacts to `document.events`.
4. `signature.events` has 24 hour retention and is keyed by `signerId`.
5. The token endpoint is `GET /api/v1/signing/{token}`. It is public, because the token is the credential. It returns 404 for an invalid or revoked token, 410 for an expired one and 409 for a used one.

## Follow-ups

- Idempotent consumers (`processed_events`, unique `event_id`) in signature-service and notification-service.
- Retry and dead letter topics for both consumers.
- Transactional outbox for the publish step.
- Revoke tokens when a document is cancelled.
- Rate limiting on the signing endpoint (V2).