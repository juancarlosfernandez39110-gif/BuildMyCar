-- Mantenimiento de un coche. Al borrar el coche se borra todo.
-- Las claves foráneas ya crean los índices por coche.

-- Últimos kilómetros que ha indicado el usuario. Sin fila, no se saben.
CREATE TABLE car_mileages (
    car_id     BIGINT NOT NULL,
    km         INT    NOT NULL,
    updated_on DATE   NOT NULL,
    PRIMARY KEY (car_id),
    CONSTRAINT fk_car_mileages_car FOREIGN KEY (car_id) REFERENCES cars (id) ON DELETE CASCADE
);

-- Lo que toca hacer, en una fecha, a unos kilómetros o lo que llegue antes. Si se repite, indica cada cuánto.
CREATE TABLE maintenance_reminders (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    car_id       BIGINT       NOT NULL,
    type         VARCHAR(20)  NOT NULL,
    name         VARCHAR(100) NULL,
    due_on       DATE         NULL,
    due_km       INT          NULL,
    every_months INT          NULL,
    every_km     INT          NULL,
    created_at   DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_maintenance_reminders_car FOREIGN KEY (car_id) REFERENCES cars (id) ON DELETE CASCADE
);

-- Lo ya hecho y lo que costó, en EUR.
CREATE TABLE maintenance_records (
    id         BIGINT         NOT NULL AUTO_INCREMENT,
    car_id     BIGINT         NOT NULL,
    type       VARCHAR(20)    NOT NULL,
    name       VARCHAR(100)   NULL,
    done_on    DATE           NOT NULL,
    km         INT            NULL,
    cost       DECIMAL(10, 2) NOT NULL,
    created_at DATETIME(6)    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_maintenance_records_car FOREIGN KEY (car_id) REFERENCES cars (id) ON DELETE CASCADE
);
