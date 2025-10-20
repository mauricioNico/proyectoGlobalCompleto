CREATE DATABASE IF NOT EXISTS universitas CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE universitas;

-- Tabla principal (agregamos `carrera`)
CREATE TABLE IF NOT EXISTS personas (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  tipo         ENUM('ALUMNO','DIRECTOR','PROFESOR','ADMINISTRATIVO') NOT NULL,
  nombre       VARCHAR(80) NOT NULL,
  apellido     VARCHAR(80) NOT NULL,
  doc_tipo     ENUM('DNI','LC','LE') NOT NULL,
  doc_numero   INT NOT NULL,
  edad         TINYINT UNSIGNED NOT NULL,
  fecha_cargo  DATE NULL,
  sueldo       DECIMAL(12,2) NULL,
  carrera      VARCHAR(120) NULL        -- ← SOLO aplica a DIRECTOR
);

-- Catálogo único y relación N:M compartida (Alumnos y Profesores)
CREATE TABLE IF NOT EXISTS cursos (
  id     BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(120) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS persona_curso (
  persona_id BIGINT NOT NULL,
  curso_id   BIGINT NOT NULL,
  PRIMARY KEY (persona_id, curso_id),
  FOREIGN KEY (persona_id) REFERENCES personas(id) ON DELETE CASCADE,
  FOREIGN KEY (curso_id)   REFERENCES cursos(id)   ON DELETE CASCADE
);
