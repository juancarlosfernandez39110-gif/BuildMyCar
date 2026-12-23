-- Aspecto elegido para el coche en 3D. Null: color inicial y carrocería habitual de su modelo.
ALTER TABLE cars
    ADD COLUMN color VARCHAR(20) NULL,
    ADD COLUMN body  VARCHAR(20) NULL;
