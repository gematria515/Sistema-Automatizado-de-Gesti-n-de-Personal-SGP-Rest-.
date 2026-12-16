/*
  Script de creación de base de datos para SGP-Rest
  Este script crea el esquema, las tablas, el usuario de la
  aplicación y carga datos de ejemplo.
  Ejecutar en MySQL Workbench conectado como root.
*/
-- Sección de administración (ejecutar una vez en un entorno de desarrollo)
drop database if exists sgprest;
drop user if exists 'sgprest_user'@'%';

-- Creación del esquema
CREATE database sgprest
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

-- Creación del usuario de la aplicación (mismos datos que application.properties)
create user 'sgprest_user'@'%' identified by 'SgpRest2026!';

-- Asignación de permisos
grant all privileges on sgprest.* to 'sgprest_user'@'%';
flush privileges;

use sgprest;

-- --- Sección de Creación de Tablas ---

-- Tabla de empleados
create table empleado (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(255) NOT NULL,
  correo VARCHAR(255) NOT NULL,
  puesto VARCHAR(255) NOT NULL,
  area VARCHAR(255) NOT NULL,
  tarifa_hora decimal(38,2) NOT NULL CHECK (tarifa_hora >= 0),
  activo boolean NOT NULL DEFAULT TRUE,
  PRIMARY KEY (id),
  unique (correo))
  ENGINE = InnoDB;

-- Tabla de turnos
create table turno (
  id BIGINT NOT NULL AUTO_INCREMENT,
  empleado_id BIGINT NOT NULL,
  fecha DATE NOT NULL,
  hora_inicio TIME(6) NOT NULL,
  hora_fin TIME(6) NOT NULL,
  area VARCHAR(255) NOT NULL,
  PRIMARY KEY (id),
  foreign key fk_turno_empleado (empleado_id) references empleado(id))
  ENGINE = InnoDB;

-- Tabla de asistencia (marcas de entrada, descanso y salida)
create table asistencia (
  id BIGINT NOT NULL AUTO_INCREMENT,
  empleado_id BIGINT,
  turno_id BIGINT,
  entrada DATETIME(6),
  salida DATETIME(6),
  tardia boolean NOT NULL DEFAULT FALSE,
  minutos_descanso BIGINT NOT NULL DEFAULT 0,
  minutos_trabajados BIGINT NOT NULL DEFAULT 0,
  inicio_descanso DATETIME(6),
  PRIMARY KEY (id),
  foreign key fk_asistencia_empleado (empleado_id) references empleado(id),
  foreign key fk_asistencia_turno (turno_id) references turno(id))
  ENGINE = InnoDB;

-- Tabla de solicitudes (vacaciones, cambio de turno, incapacidad)
create table solicitud (
  id BIGINT NOT NULL AUTO_INCREMENT,
  empleado_id BIGINT,
  tipo VARCHAR(255),
  fecha_inicio DATE,
  fecha_fin DATE,
  motivo VARCHAR(255),
  estado VARCHAR(255),
  PRIMARY KEY (id),
  foreign key fk_solicitud_empleado (empleado_id) references empleado(id))
  ENGINE = InnoDB;

-- ==========================================================
-- LOGIN Y SECURITY
-- Si sgprest ya existe, ejecutar SOLO desde esta seccion.
-- El inicio del script elimina y vuelve a crear la base.
-- ==========================================================

-- No elimina datos. Las cuentas siguientes son solo para pruebas locales.
CREATE TABLE IF NOT EXISTS perfil_acceso (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(30) NOT NULL UNIQUE,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cuenta_acceso (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(75) NOT NULL UNIQUE,
    password VARCHAR(512) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    perfil_id BIGINT NOT NULL,
    empleado_id BIGINT UNIQUE,
    PRIMARY KEY (id),
    FOREIGN KEY (perfil_id) REFERENCES perfil_acceso(id),
    FOREIGN KEY (empleado_id) REFERENCES empleado(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS uniforme (
    id_uniforme BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    categoria VARCHAR(50) NOT NULL, -- Ej: Camisas, Pantalones, Calzado, EPP
    tallas_disponibles VARCHAR(60) DEFAULT 'S,M,L,XL',
    stock INT NOT NULL DEFAULT 0,
    ruta_imagen VARCHAR(500),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id_uniforme)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS requisicion_uniforme (
    id_requisicion BIGINT NOT NULL AUTO_INCREMENT,
    id_empleado BIGINT NOT NULL,
    fecha_solicitud DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    estado VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE', -- PENDIENTE, APROBADA, ENTREGADA, RECHAZADA
    total_prendas INT NOT NULL DEFAULT 0,
    observaciones VARCHAR(255),
    PRIMARY KEY (id_requisicion),
    CONSTRAINT fk_req_empleado FOREIGN KEY (id_empleado) REFERENCES empleado(id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS requisicion_detalle (
    id_detalle BIGINT NOT NULL AUTO_INCREMENT,
    id_requisicion BIGINT NOT NULL,
    id_uniforme BIGINT NOT NULL,
    talla VARCHAR(15) NOT NULL,
    cantidad INT NOT NULL,
    PRIMARY KEY (id_detalle),
    CONSTRAINT fk_det_requisicion FOREIGN KEY (id_requisicion) REFERENCES requisicion_uniforme(id_requisicion) ON DELETE CASCADE,
    CONSTRAINT fk_det_uniforme FOREIGN KEY (id_uniforme) REFERENCES uniforme(id_uniforme)
) ENGINE = InnoDB;


USE sgprest;

CREATE TABLE IF NOT EXISTS historial_solicitud (
    id BIGINT NOT NULL AUTO_INCREMENT,
    solicitud_id BIGINT NOT NULL,
    cuenta_acceso_id BIGINT NOT NULL,
    estado_anterior VARCHAR(30) NOT NULL,
    estado_nuevo VARCHAR(30) NOT NULL,
    fecha_cambio DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (solicitud_id) REFERENCES solicitud(id),
    FOREIGN KEY (cuenta_acceso_id) REFERENCES cuenta_acceso(id)
) ENGINE=InnoDB;

-- --- Sección de Datos de Ejemplo ---

INSERT INTO empleado (nombre, correo, puesto, area, tarifa_hora, activo) VALUES
('Ana Torres', 'ana.torres@lamesa.cr', 'Jefa de cocina', 'Cocina', 3200.00, true),
('Luis Ortega', 'luis.ortega@lamesa.cr', 'Mesero', 'Salón', 2100.00, true),
('Valentina Cruz', 'valentina.cruz@lamesa.cr', 'Bartender', 'Barra', 2300.00, true),
('Diego Mora', 'diego.mora@lamesa.cr', 'Ayudante de cocina', 'Cocina', 1900.00, true),
('Sofía Jiménez', 'sofia.jimenez@lamesa.cr', 'Cajera', 'Caja', 2000.00, true);

-- Turnos de la semana actual (fechas relativas a hoy para que la demo siempre tenga datos)
INSERT INTO turno (empleado_id, fecha, hora_inicio, hora_fin, area) VALUES
(1, CURDATE(), '08:00', '16:00', 'Cocina'),
(2, CURDATE(), '14:00', '22:00', 'Salón'),
(3, CURDATE(), '16:00', '23:00', 'Barra'),
(4, CURDATE(), '08:00', '16:00', 'Cocina'),
(5, CURDATE(), '10:00', '18:00', 'Caja'),
(1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '08:00', '16:00', 'Cocina'),
(2, DATE_ADD(CURDATE(), INTERVAL 1 DAY), '14:00', '22:00', 'Salón'),
(3, DATE_ADD(CURDATE(), INTERVAL 2 DAY), '16:00', '23:00', 'Barra');

INSERT INTO solicitud (empleado_id, tipo, fecha_inicio, fecha_fin, motivo, estado) VALUES
(1, 'VACACIONES', DATE_ADD(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'Viaje familiar programado', 'PENDIENTE'),
(2, 'CAMBIO_TURNO', DATE_ADD(CURDATE(), INTERVAL 4 DAY), DATE_ADD(CURDATE(), INTERVAL 4 DAY), 'Solicito turno de mañana', 'PENDIENTE');

INSERT INTO uniforme (nombre, descripcion, categoria, tallas_disponibles, stock, activo) VALUES
('Camisa Polo Institucional', 'Polo pique transpirable con logo bordado', 'Camisas', 'XS,S,M,L,XL', 40, TRUE),
('Pantalón Cargo Operativo', 'Tela antidesgarro con bolsillos laterales', 'Pantalones', '28,30,32,34,36', 25, TRUE),
('Zapato de Seguridad', 'Puntera compuesta y suela antideslizante', 'Calzado', '38,39,40,41,42,43', 18, TRUE),
('Chaleco Reflectivo', 'Alta visibilidad con cierre frontal', 'EPP', 'S,M,L,XL', 30, TRUE);


INSERT IGNORE INTO perfil_acceso (nombre) VALUES ('ADMIN'), ('EMPLEADO');

INSERT INTO cuenta_acceso (username, password, activo, perfil_id, empleado_id)
SELECT 'admin.demo', '$2y$10$RL8l8D2NTh7HrQljr.0byOZh6UM0oO8zsrJNsObXLlMB7hFUkl.s.', TRUE, p.id, NULL
FROM perfil_acceso p WHERE p.nombre = 'ADMIN'
AND NOT EXISTS (SELECT 1 FROM cuenta_acceso WHERE username = 'admin.demo');

INSERT INTO cuenta_acceso (username, password, activo, perfil_id, empleado_id)
SELECT 'ana.demo', '$2y$10$ba/5wcJZ58YsFAL/M6Q8vu21Zc7pLocfEZRfVN4lzwfIRjWgLj2rO', TRUE, p.id, e.id
FROM perfil_acceso p, empleado e
WHERE p.nombre = 'EMPLEADO' AND e.correo = 'ana.torres@lamesa.cr'
AND NOT EXISTS (SELECT 1 FROM cuenta_acceso WHERE username = 'ana.demo' OR empleado_id = e.id);

INSERT INTO cuenta_acceso (username, password, activo, perfil_id, empleado_id)
SELECT 'luis.demo', '$2y$10$3hE6FS6bAuII4hmG2Psd3eAlp2pgGkoO06d60zkVp4SIzQOgkqtX2', TRUE, p.id, e.id
FROM perfil_acceso p, empleado e
WHERE p.nombre = 'EMPLEADO' AND e.correo = 'luis.ortega@lamesa.cr'
AND NOT EXISTS (SELECT 1 FROM cuenta_acceso WHERE username = 'luis.demo' OR empleado_id = e.id);

