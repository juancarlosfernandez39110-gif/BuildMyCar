-- Coches del garaje. La clave foránea ya crea el índice por usuario.
CREATE TABLE cars (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    user_id       BIGINT        NOT NULL,
    brand         VARCHAR(50)   NOT NULL,
    model         VARCHAR(100)  NOT NULL,
    year          INT           NOT NULL,
    engine        VARCHAR(100)  NOT NULL,
    license_plate VARCHAR(15)   NULL,
    notes         VARCHAR(2000) NULL,
    created_at    DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_cars_user FOREIGN KEY (user_id) REFERENCES users (id)
);
