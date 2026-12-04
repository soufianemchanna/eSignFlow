create table signing_tokens(
    id uuid primary key,
    signer_id uuid not null,
    document_id uuid not null,
    signer_name varchar(255) not null,
    signer_email varchar(255) not null,
    document_title varchar(255) not null,
    token_hash varchar(64) not null,
    expires_at timestamptz not null,
    used_at timestamptz,
    revoked_at timestamptz,
    created_at timestamptz default now() not null,
    constraint uq_signing_tokens_token_hash unique (token_hash)
);

CREATE INDEX idx_signing_tokens_signer_id   ON signing_tokens (signer_id);
CREATE INDEX idx_signing_tokens_document_id ON signing_tokens (document_id);