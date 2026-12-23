-- Código QR de un build: quien lo escanea lo ve sin cuenta. Sin fila, el build no tiene QR.
-- Apunta al proyecto y no a shared_builds: volver a compartirlo hace que el cartel ya impreso sirva de nuevo.
-- El código distingue mayúsculas de minúsculas.
CREATE TABLE build_qr_codes (
    project_id BIGINT      NOT NULL,
    code       VARCHAR(32) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (project_id),
    CONSTRAINT uk_build_qr_codes_code UNIQUE (code),
    CONSTRAINT fk_build_qr_codes_project FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE
);
