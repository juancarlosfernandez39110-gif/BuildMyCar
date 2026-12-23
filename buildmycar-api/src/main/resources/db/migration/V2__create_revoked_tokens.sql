-- Sesiones cerradas antes de caducar. El índice sirve para borrar las que ya han caducado.
CREATE TABLE revoked_tokens (
    token_id   CHAR(36)    CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    PRIMARY KEY (token_id),
    INDEX idx_revoked_tokens_expires_at (expires_at)
);
