-- Potencia de un coche antes y después de montar unas piezas, en CV. Las cifras las pone el usuario.
-- power_after queda vacío hasta que se mide.
CREATE TABLE power_gains (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    car_id       BIGINT        NOT NULL,
    power_before DECIMAL(5, 1) NOT NULL,
    power_after  DECIMAL(5, 1) NULL,
    source       VARCHAR(20)   NOT NULL,
    measured_on  DATE          NOT NULL,
    created_at   DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_power_gains_car FOREIGN KEY (car_id) REFERENCES cars (id) ON DELETE CASCADE
);

-- Modificaciones a las que se debe cada mejora: su coste real es lo que ha costado.
CREATE TABLE power_gain_modifications (
    power_gain_id   BIGINT NOT NULL,
    modification_id BIGINT NOT NULL,
    PRIMARY KEY (power_gain_id, modification_id),
    CONSTRAINT fk_power_gain_modifications_gain FOREIGN KEY (power_gain_id)
        REFERENCES power_gains (id) ON DELETE CASCADE,
    CONSTRAINT fk_power_gain_modifications_modification FOREIGN KEY (modification_id)
        REFERENCES modifications (id) ON DELETE CASCADE
);
