-- Peticiones a la IA de cada usuario y día, para aplicar el límite diario. No guarda lo que se pregunta ni lo que responde.
CREATE TABLE ai_usage (
    user_id  BIGINT NOT NULL,
    used_on  DATE   NOT NULL,
    requests INT    NOT NULL,
    PRIMARY KEY (user_id, used_on),
    CONSTRAINT fk_ai_usage_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);
