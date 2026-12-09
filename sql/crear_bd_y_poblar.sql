DROP DATABASE IF EXISTS fotolumen;
CREATE DATABASE fotolumen CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fotolumen;

CREATE TABLE cliente (
     codigo VARCHAR(8) PRIMARY KEY,
     nombre VARCHAR(100) NOT NULL,
     correo VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE reserva_foto (
      codigo VARCHAR(8) PRIMARY KEY,
      descripcion VARCHAR(255) NOT NULL,
      cantidad_sesiones INT NOT NULL,
      estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
      tipo VARCHAR(20) NOT NULL,
      codigo_cliente VARCHAR(8) NOT NULL,
      CONSTRAINT chk_sesiones CHECK (cantidad_sesiones BETWEEN 1 AND 100),
      CONSTRAINT chk_estado   CHECK (estado IN ('Pendiente','En proceso','Finalizada')),
      CONSTRAINT chk_tipo     CHECK (tipo IN ('Retrato','Producto')),
      FOREIGN KEY (codigo_cliente) REFERENCES cliente(codigo)
);

CREATE TABLE retrato (
     codigo_reserva VARCHAR(8) PRIMARY KEY,
     cantidad_personas INT NOT NULL,
     fondo VARCHAR(20) NOT NULL,
     CONSTRAINT chk_personas CHECK (cantidad_personas BETWEEN 1 AND 500),
     CONSTRAINT chk_fondo    CHECK (fondo IN ('simple','especial')),
     FOREIGN KEY (codigo_reserva) REFERENCES reserva_foto(codigo) ON DELETE CASCADE
);

CREATE TABLE producto (
      codigo_reserva VARCHAR(8) PRIMARY KEY,
      escala VARCHAR(20) NOT NULL,
      edicion VARCHAR(20) NOT NULL,
      CONSTRAINT chk_escala  CHECK (escala  IN ('pequeña','grande')),
      CONSTRAINT chk_edicion CHECK (edicion IN ('básica','avanzada')),
      FOREIGN KEY (codigo_reserva) REFERENCES reserva_foto(codigo) ON DELETE CASCADE
);

INSERT INTO cliente (codigo, nombre, correo) VALUES
('ENT-0001', 'Agencia Austral SpA', 'contacto@austral.cl'),
('ENT-0002', 'Comercial Cordillera', 'ventas@cordillera.cl');

INSERT INTO reserva_foto (codigo, descripcion, cantidad_sesiones, estado, tipo, codigo_cliente) VALUES
('FOT-0001', 'Sesión corporativa equipo', 2, 'Pendiente', 'Retrato', 'ENT-0001'),
('FOT-0002', 'Catálogo productos invierno', 3, 'En proceso', 'Producto', 'ENT-0002'),
('FOT-0003', 'Retrato individual prensa', 1, 'Finalizada', 'Retrato', 'ENT-0001');

INSERT INTO retrato (codigo_reserva, cantidad_personas, fondo) VALUES
('FOT-0001', 10, 'especial'),
('FOT-0003', 1, 'simple');

INSERT INTO producto (codigo_reserva, escala, edicion) VALUES
('FOT-0002', 'grande', 'avanzada');