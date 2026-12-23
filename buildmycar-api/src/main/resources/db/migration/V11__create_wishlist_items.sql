-- Lista de deseos: piezas que el usuario quiere. Si la pieza se borra, sale de la lista.
-- La clave única, que empieza por el usuario, evita repetidas y sirve para listar las suyas.
CREATE TABLE wishlist_items (
    id      BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    part_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_wishlist_items_user_part UNIQUE (user_id, part_id),
    CONSTRAINT fk_wishlist_items_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_wishlist_items_part FOREIGN KEY (part_id) REFERENCES parts (id) ON DELETE CASCADE
);
