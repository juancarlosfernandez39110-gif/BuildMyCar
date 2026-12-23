-- Piezas del catálogo (sin usuario, de solo lectura) y piezas personales (con usuario).
-- La clave foránea ya crea el índice por usuario.
CREATE TABLE parts (
    id               BIGINT         NOT NULL AUTO_INCREMENT,
    user_id          BIGINT         NULL,
    brand            VARCHAR(30)    NULL,
    name             VARCHAR(60)    NOT NULL,
    category         VARCHAR(20)    NOT NULL,
    price            DECIMAL(10, 2) NOT NULL,
    -- Día en que se vio ese precio en el enlace; vacío si es una estimación.
    price_checked_on DATE           NULL,
    url              VARCHAR(500)   NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_parts_user FOREIGN KEY (user_id) REFERENCES users (id)
);
