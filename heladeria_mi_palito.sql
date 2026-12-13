CREATE DATABASE IF NOT EXISTS heladeria_mi_palito
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE heladeria_mi_palito;

CREATE TABLE IF NOT EXISTS trabajadores (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  apellido VARCHAR(80) NOT NULL,
  correo VARCHAR(150) NOT NULL UNIQUE,
  rol ENUM('ADMINISTRADOR','CAJERO') NOT NULL
);

CREATE TABLE IF NOT EXISTS helados (
  codigo VARCHAR(9) PRIMARY KEY,
  tipo ENUM('MAQUINA','ARTESANAL') NOT NULL,
  nombre VARCHAR(100) NOT NULL,
  precio_base INT NOT NULL CHECK (precio_base >= 0),
  tamano ENUM('PEQUENO','MEDIANO','GRANDE') NOT NULL,
  fecha_registro DATE NOT NULL,
  estado ENUM('DISPONIBLE','AGOTADO','DESCONTINUADO') NOT NULL DEFAULT 'DISPONIBLE',
  sabor VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS helados_maquina (
  codigo VARCHAR(9) PRIMARY KEY,
  tipo_mezcla ENUM('SIMPLE','ALIADO') NOT NULL,
  segundo_sabor VARCHAR(100) NULL,
  banado_chocolate BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_maquina_helado FOREIGN KEY (codigo) REFERENCES helados(codigo) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS helados_artesanales (
  codigo VARCHAR(9) PRIMARY KEY,
  cantidad_bolas TINYINT NOT NULL CHECK (cantidad_bolas IN (1,2)),
  tipo_base ENUM('LECHE','AGUA') NOT NULL,
  envase ENUM('ML_420','ML_800') NOT NULL,
  CONSTRAINT fk_artesanal_helado FOREIGN KEY (codigo) REFERENCES helados(codigo) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS ventas (
  id INT AUTO_INCREMENT PRIMARY KEY,
  codigo_helado VARCHAR(9) NOT NULL,
  trabajador_id INT NOT NULL,
  total INT NOT NULL,
  fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_venta_helado FOREIGN KEY (codigo_helado) REFERENCES helados(codigo),
  CONSTRAINT fk_venta_trabajador FOREIGN KEY (trabajador_id) REFERENCES trabajadores(id)
);

INSERT IGNORE INTO trabajadores(nombre, apellido, correo, rol)
VALUES ('Administrador','Mi Palito','admin@mipalito.cl','ADMINISTRADOR'),
       ('Cajero','Demo','cajero@mipalito.cl','CAJERO');
