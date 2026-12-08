
DROP DATABASE IF EXISTS sellocraft;
CREATE DATABASE sellocraft CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sellocraft;

CREATE TABLE comprador (
    codigo VARCHAR(10) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(120) NOT NULL,
    PRIMARY KEY (codigo)
);

CREATE TABLE orden_sello (
    codigo VARCHAR(10) NOT NULL,
    tipo ENUM('MANUAL', 'AUTOMATICO') NOT NULL,
    descripcion VARCHAR(255) NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad BETWEEN 1 AND 100),
    estado ENUM('Pendiente', 'En proceso', 'Finalizada') NOT NULL DEFAULT 'Pendiente',
    codigo_comprador VARCHAR(10) NOT NULL,
    PRIMARY KEY (codigo),
    CONSTRAINT fk_orden_comprador
        FOREIGN KEY (codigo_comprador)
        REFERENCES comprador(codigo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE TABLE sello_manual (
    codigo_orden VARCHAR(10) NOT NULL,
    caracteres INT NOT NULL CHECK (caracteres BETWEEN 1 AND 500),
    material ENUM('goma', 'polímero') NOT NULL,
    PRIMARY KEY (codigo_orden),
    CONSTRAINT fk_manual_orden
        FOREIGN KEY (codigo_orden)
        REFERENCES orden_sello(codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE sello_automatico (
    codigo_orden VARCHAR(10) NOT NULL,
    tamano ENUM('pequeño', 'grande') NOT NULL,
    tinta ENUM('negra', 'color') NOT NULL,
    PRIMARY KEY (codigo_orden),
    CONSTRAINT fk_automatico_orden
        FOREIGN KEY (codigo_orden)
        REFERENCES orden_sello(codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

-- datos de ejemplo que pidio --
INSERT INTO comprador (codigo, nombre, correo) VALUES
('ENT-0001', 'Estudio Gráfico Norte', 'contacto@graficonorte.cl'),
('ENT-0002', 'Notaría Ficticia Central', 'tramites@notariacentral.cl'),
('ENT-0003', 'Clínica Dental Sur', 'recepcion@dentalsur.cl');

INSERT INTO orden_sello (codigo, tipo, descripcion, cantidad, estado, codigo_comprador) VALUES
('SEL-0001', 'MANUAL', 'Timbre institucional con logo', 2, 'Pendiente', 'ENT-0001');
INSERT INTO sello_manual (codigo_orden, caracteres, material) VALUES
('SEL-0001', 10, 'polímero');

INSERT INTO orden_sello (codigo, tipo, descripcion, cantidad, estado, codigo_comprador) VALUES
('SEL-0002', 'AUTOMATICO', 'Sello automático firma gerencia', 3, 'En proceso', 'ENT-0002');
INSERT INTO sello_automatico (codigo_orden, tamano, tinta) VALUES
('SEL-0002', 'grande', 'color');

INSERT INTO orden_sello (codigo, tipo, descripcion, cantidad, estado, codigo_comprador) VALUES
('SEL-0003', 'MANUAL', 'Timbre de recepción de documentos', 1, 'Finalizada', 'ENT-0003');
INSERT INTO sello_manual (codigo_orden, caracteres, material) VALUES
('SEL-0003', 20, 'goma');

CREATE USER IF NOT EXISTS 'sellocraft_user'@'localhost' IDENTIFIED BY 'sellocraft123';
GRANT SELECT, INSERT, UPDATE, DELETE ON sellocraft.* TO 'sellocraft_user'@'localhost';
FLUSH PRIVILEGES;
