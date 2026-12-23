-- Suscripción de cada usuario a la IA, comprada en Google Play. Cobra Google: aquí no hay datos de pago.
CREATE TABLE ai_subscriptions (
    user_id        BIGINT      NOT NULL,
    purchase_token VARCHAR(1000) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    plan           VARCHAR(20) NOT NULL,
    -- Plan al que cambia al renovarse, si el usuario lo ha pedido.
    next_plan      VARCHAR(20),
    -- Último pago. Cuando cambia, empieza otro mes y las peticiones vuelven a cero.
    order_id       VARCHAR(100),
    -- Hasta cuándo da acceso, en UTC. Sin fecha, no lo da.
    access_until   DATETIME(6),
    renews         BOOLEAN     NOT NULL,
    requests       INT         NOT NULL,
    checked_at     DATETIME(6) NOT NULL,
    PRIMARY KEY (user_id),
    CONSTRAINT uk_ai_subscriptions_token UNIQUE (purchase_token),
    CONSTRAINT fk_ai_subscriptions_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);
