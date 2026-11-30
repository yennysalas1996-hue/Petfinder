-- =====================================================================
-- Base de datos: petfinder_db
-- Proyecto: Petfinder
-- Evidencia: GA7-220501096-AA2-EV01
-- Motor: MySQL 8.0
-- =====================================================================

DROP DATABASE IF EXISTS petfinder_db;
CREATE DATABASE petfinder_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE petfinder_db;

-- ---------------------------------------------------------------------
-- Tabla adoptante
-- ---------------------------------------------------------------------
CREATE TABLE adoptante (
    id_adoptante    INT AUTO_INCREMENT PRIMARY KEY,
    documento       VARCHAR(20)  NOT NULL UNIQUE,
    nombres         VARCHAR(80)  NOT NULL,
    apellidos       VARCHAR(80)  NOT NULL,
    telefono        VARCHAR(20)  NULL,
    correo          VARCHAR(120) NULL,
    direccion       VARCHAR(150) NULL,
    fecha_registro  DATE         NOT NULL DEFAULT (CURRENT_DATE)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Tabla mascota
-- ---------------------------------------------------------------------
CREATE TABLE mascota (
    id_mascota      INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(60)  NOT NULL,
    especie         ENUM('PERRO','GATO','AVE','OTRO') NOT NULL,
    raza            VARCHAR(60)  NULL,
    edad_meses      INT          NULL,
    sexo            ENUM('MACHO','HEMBRA') NOT NULL,
    estado          ENUM('DISPONIBLE','EN_PROCESO','ADOPTADO') NOT NULL DEFAULT 'DISPONIBLE',
    descripcion     VARCHAR(255) NULL,
    fecha_ingreso   DATE         NOT NULL DEFAULT (CURRENT_DATE)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Tabla solicitud_adopcion
-- ---------------------------------------------------------------------
CREATE TABLE solicitud_adopcion (
    id_solicitud    INT AUTO_INCREMENT PRIMARY KEY,
    id_mascota      INT          NOT NULL,
    id_adoptante    INT          NOT NULL,
    fecha_solicitud DATE         NOT NULL DEFAULT (CURRENT_DATE),
    estado          ENUM('PENDIENTE','APROBADA','RECHAZADA') NOT NULL DEFAULT 'PENDIENTE',
    observaciones   VARCHAR(255) NULL,
    CONSTRAINT fk_solicitud_mascota
        FOREIGN KEY (id_mascota) REFERENCES mascota (id_mascota)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_solicitud_adoptante
        FOREIGN KEY (id_adoptante) REFERENCES adoptante (id_adoptante)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
-- Datos de ejemplo
-- ---------------------------------------------------------------------
INSERT INTO adoptante (documento, nombres, apellidos, telefono, correo, direccion) VALUES
    ('1020304050', 'Yenny',  'Salas',    '3105550001', 'yenny.salas@correo.com', 'Calle 10 # 5-20'),
    ('1098765432', 'Carlos', 'Ramirez',  '3205550002', 'carlos.ramirez@correo.com', 'Carrera 8 # 12-45'),
    ('1011223344', 'Laura',  'Gomez',    '3155550003', 'laura.gomez@correo.com', 'Avenida 3 # 9-11');

INSERT INTO mascota (nombre, especie, raza, edad_meses, sexo, estado, descripcion) VALUES
    ('Rocky',  'PERRO', 'Labrador',      18, 'MACHO',  'DISPONIBLE', 'Perro jugueton y sociable'),
    ('Michi',  'GATO',  'Criollo',        8, 'HEMBRA', 'DISPONIBLE', 'Gata tranquila y carinosa'),
    ('Luna',   'PERRO', 'Beagle',         30, 'HEMBRA', 'EN_PROCESO', 'Buena con ninos'),
    ('Piolin', 'AVE',   'Canario',        6, 'MACHO',  'DISPONIBLE', 'Ave cantora');

INSERT INTO solicitud_adopcion (id_mascota, id_adoptante, estado, observaciones) VALUES
    (1, 1, 'PENDIENTE', 'Solicitud inicial'),
    (3, 2, 'APROBADA',  'Cumple con los requisitos');

-- ---------------------------------------------------------------------
-- Usuario opcional de aplicacion (recomendado para produccion)
-- ---------------------------------------------------------------------
-- CREATE USER 'petfinder_app'@'localhost' IDENTIFIED BY 'Petfinder2026*';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON petfinder_db.* TO 'petfinder_app'@'localhost';
-- FLUSH PRIVILEGES;
