-- Este script se ejecuta automáticamente cuando el contenedor
-- de PostgreSQL arranca por primera vez.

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

INSERT INTO cursos (titulo, descripcion, instructor, zona_horaria, estado) VALUES
    ('Sistemas Distribuidos', 'Arquitecturas distribuidas modernas', 'Dr. López', 'America/Mexico_City', 'ACTIVO'),
    ('Cloud Computing', 'AWS, Azure y microservicios', 'Dra. García', 'America/New_York', 'ACTIVO'),
    ('Programación Concurrente', 'Hilos, semáforos y actores', 'Dr. Martínez', 'Europe/Madrid', 'ACTIVO');
