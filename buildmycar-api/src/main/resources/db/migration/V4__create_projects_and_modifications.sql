-- Al borrar un coche se borran sus proyectos, y con cada proyecto sus modificaciones.
-- Las claves foráneas ya crean los índices por coche y por proyecto.
CREATE TABLE projects (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    car_id     BIGINT       NOT NULL,
    name       VARCHAR(100) NOT NULL,
    created_at DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_projects_car FOREIGN KEY (car_id) REFERENCES cars (id) ON DELETE CASCADE
);

-- Los costes son por unidad y en EUR.
CREATE TABLE modifications (
    id           BIGINT         NOT NULL AUTO_INCREMENT,
    project_id   BIGINT         NOT NULL,
    name         VARCHAR(100)   NOT NULL,
    category     VARCHAR(20)    NOT NULL,
    status       VARCHAR(20)    NOT NULL,
    quantity     INT            NOT NULL,
    planned_cost DECIMAL(10, 2) NOT NULL,
    actual_cost  DECIMAL(10, 2) NULL,
    created_at   DATETIME(6)    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_modifications_project FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE
);
