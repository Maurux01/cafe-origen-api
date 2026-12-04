-- Base de datos para cafe-origen-api
-- Ejecutar con: psql -U postgres -f C:\Users\USER\Downloads\cafe_db.sql

CREATE ROLE cafe_app LOGIN PASSWORD 'cafe_app';
CREATE DATABASE cafe OWNER cafe_app;

\c cafe

CREATE SCHEMA cafe AUTHORIZATION cafe_app;

CREATE TABLE cafe.categorias (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255)
);

CREATE TABLE cafe.productos (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255),
    descripcion VARCHAR(255),
    precio INTEGER NOT NULL,
    categoria_id BIGINT REFERENCES cafe.categorias(id)
);

GRANT ALL ON SCHEMA cafe TO cafe_app;
GRANT ALL ON ALL TABLES IN SCHEMA cafe TO cafe_app;
GRANT ALL ON ALL SEQUENCES IN SCHEMA cafe TO cafe_app;

-- Datos de ejemplo (opcional)
-- INSERT INTO cafe.categorias (nombre) VALUES ('Bebidas'), ('Pasteles');
-- INSERT INTO cafe.productos (nombre, descripcion, precio, categoria_id)
-- VALUES ('Cafe Origen', 'Cafe de especialidad', 12000, 1);
