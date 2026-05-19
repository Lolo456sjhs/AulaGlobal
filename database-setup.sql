-- ============================================================
--  AulaGlobal - Script de inicialización de PostgreSQL
--  Ejecutar en pgAdmin o psql ANTES de arrancar los servicios
-- ============================================================

-- 1. Crear la base de datos
CREATE DATABASE aulaglobal;

-- 2. Conectarse a la BD: \c aulaglobal

-- Las tablas las crea Hibernate automáticamente (ddl-auto=update)
-- pero puedes crearlas manualmente si prefieres:

CREATE TABLE IF NOT EXISTS cursos (
    id              BIGSERIAL PRIMARY KEY,
    titulo          VARCHAR(255) NOT NULL,
    descripcion     VARCHAR(1000),
    instructor      VARCHAR(255),
    zona_horaria    VARCHAR(100),
    fecha_inicio    TIMESTAMP,
    estado          VARCHAR(50) DEFAULT 'ACTIVO'
);

CREATE TABLE IF NOT EXISTS inscripciones (
    curso_id    BIGINT REFERENCES cursos(id),
    usuario_id  BIGINT,
    PRIMARY KEY (curso_id, usuario_id)
);

CREATE TABLE IF NOT EXISTS trazos_pizarra (
    id          BIGSERIAL PRIMARY KEY,
    curso_id    BIGINT,
    usuario_id  BIGINT,
    x1          DOUBLE PRECISION,
    y1          DOUBLE PRECISION,
    x2          DOUBLE PRECISION,
    y2          DOUBLE PRECISION,
    color       VARCHAR(20),
    grosor      INTEGER,
    accion      VARCHAR(20) DEFAULT 'DIBUJAR',
    timestamp   TIMESTAMP DEFAULT NOW()
);

-- Datos de prueba
INSERT INTO cursos (titulo, descripcion, instructor, zona_horaria, estado)
VALUES
    ('Sistemas Distribuidos',
     'Arquitecturas distribuidas modernas: CAP, consistencia eventual, replicación',
     'Dr. López', 'America/Mexico_City', 'ACTIVO'),
    ('Cloud Computing',
     'AWS, Azure, GCP y microservicios en producción',
     'Dra. García', 'America/New_York', 'ACTIVO'),
    ('Programación Concurrente',
     'Hilos, semáforos, monitores y actores',
     'Dr. Martínez', 'Europe/Madrid', 'ACTIVO');

-- Verificar
SELECT id, titulo, instructor, zona_horaria, estado FROM cursos;
