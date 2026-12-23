-- Fotos de un coche. Si se hicieron para un proyecto, también lo indican.
-- Al borrar el coche se borran; al borrar solo el proyecto, la foto se queda en el coche.
CREATE TABLE photos (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    car_id     BIGINT      NOT NULL,
    project_id BIGINT      NULL,
    stage      VARCHAR(20) NOT NULL,
    taken_on   DATE        NOT NULL,
    width      INT         NOT NULL,
    height     INT         NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_photos_car FOREIGN KEY (car_id) REFERENCES cars (id) ON DELETE CASCADE,
    CONSTRAINT fk_photos_project FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE SET NULL
);

-- Las imágenes van aparte para que listar fotos no las lea. Siempre son JPEG.
CREATE TABLE photo_files (
    photo_id  BIGINT     NOT NULL,
    image     MEDIUMBLOB NOT NULL,
    thumbnail MEDIUMBLOB NOT NULL,
    PRIMARY KEY (photo_id),
    CONSTRAINT fk_photo_files_photo FOREIGN KEY (photo_id) REFERENCES photos (id) ON DELETE CASCADE
);
