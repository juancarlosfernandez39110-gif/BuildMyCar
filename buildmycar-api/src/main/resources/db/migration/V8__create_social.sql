-- Perfil público, opcional: quien no lo crea no aparece en ningún sitio.
-- removed_at: día en que lo retiró la moderación; vacío si está visible.
CREATE TABLE profiles (
    user_id    BIGINT       NOT NULL,
    username   VARCHAR(20)  NOT NULL,
    bio        VARCHAR(300) NULL,
    created_at DATETIME(6)  NOT NULL,
    removed_at DATETIME(6)  NULL,
    PRIMARY KEY (user_id),
    CONSTRAINT uk_profiles_username UNIQUE (username),
    CONSTRAINT fk_profiles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- Un proyecto está compartido si tiene fila aquí. Los costes se ocultan salvo que el dueño los enseñe.
CREATE TABLE shared_builds (
    project_id  BIGINT        NOT NULL,
    description VARCHAR(1000) NULL,
    show_costs  BOOLEAN       NOT NULL,
    shared_at   DATETIME(6)   NOT NULL,
    removed_at  DATETIME(6)   NULL,
    PRIMARY KEY (project_id),
    CONSTRAINT fk_shared_builds_project FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE
);

-- Cada denuncia es de un build o de un perfil, y cada usuario tiene una como máximo por cada uno.
-- Apunta al proyecto y no a shared_builds: dejar de compartir y volver a hacerlo no borra las denuncias.
CREATE TABLE reports (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    reporter_id     BIGINT       NOT NULL,
    project_id      BIGINT       NULL,
    profile_user_id BIGINT       NULL,
    reason          VARCHAR(20)  NOT NULL,
    details         VARCHAR(500) NULL,
    created_at      DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_reports_project UNIQUE (reporter_id, project_id),
    CONSTRAINT uk_reports_profile UNIQUE (reporter_id, profile_user_id),
    CONSTRAINT fk_reports_reporter FOREIGN KEY (reporter_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_reports_project FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE,
    CONSTRAINT fk_reports_profile_user FOREIGN KEY (profile_user_id) REFERENCES users (id) ON DELETE CASCADE
);
