CREATE DATABASE IF NOT EXISTS rutalimpia
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE rutalimpia;

-- TABLA CONTRATANTE
CREATE TABLE IF NOT EXISTS contratante (
    codigo VARCHAR(8) PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    correo VARCHAR(254) NOT NULL,

    CONSTRAINT chk_contratante_codigo
        CHECK (LENGTH(codigo) = 8),

    CONSTRAINT chk_nombre
        CHECK (LENGTH(nombre) > 0),

    CONSTRAINT chk_correo
        CHECK (LENGTH(correo) > 0)

) ENGINE=InnoDB;

-- TABLA ORDEN_LIMPIEZA
CREATE TABLE IF NOT EXISTS orden_limpieza (
    codigo VARCHAR(8) PRIMARY KEY,
    descripcion VARCHAR(500) NOT NULL,
    cantidad_visitas NUMERIC(3,0) NOT NULL,
    estado VARCHAR(10) NOT NULL DEFAULT 'Pendiente',
    tipo VARCHAR(16) NOT NULL,
    contratante_codigo VARCHAR(8) NOT NULL,

    CONSTRAINT chk_orden_codigo
        CHECK (LENGTH(codigo) = 8),

    CONSTRAINT chk_descripcion
        CHECK (LENGTH(descripcion) > 0),

    CONSTRAINT chk_cantidad_visitas
        CHECK (cantidad_visitas BETWEEN 1 AND 100),

    CONSTRAINT chk_estado
        CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada')),

    CONSTRAINT chk_tipo
        CHECK (tipo IN ('Vidrios', 'Tapices')),

    CONSTRAINT fk_orden_contratante
        FOREIGN KEY (contratante_codigo)
        REFERENCES contratante(codigo)

) ENGINE=InnoDB;

-- TABLA LIMPIEZA_VIDRIOS
CREATE TABLE IF NOT EXISTS limpieza_vidrios (
    codigo VARCHAR(8) PRIMARY KEY,
    metros_cuadrados NUMERIC(6,2) NOT NULL,
    acceso VARCHAR(8) NOT NULL,

    CONSTRAINT chk_metros_cuadrados
        CHECK (metros_cuadrados BETWEEN 1 AND 500),

    CONSTRAINT chk_acceso
        CHECK (acceso IN ('normal', 'especial')),

    CONSTRAINT fk_vidrios_orden
        FOREIGN KEY (codigo)
        REFERENCES orden_limpieza(codigo)

) ENGINE=InnoDB;

-- TABLA LIMPIEZA_TAPICES
CREATE TABLE IF NOT EXISTS limpieza_tapices (
    codigo VARCHAR(8) PRIMARY KEY,
    material VARCHAR(30) NOT NULL,
    tratamiento VARCHAR(30) NOT NULL,

    CONSTRAINT chk_material
        CHECK (material IN ('tela', 'cuero')),

    CONSTRAINT chk_tratamiento
        CHECK (tratamiento IN ('normal', 'profundo')),

    CONSTRAINT fk_tapices_orden
        FOREIGN KEY (codigo)
        REFERENCES orden_limpieza(codigo)

) ENGINE=InnoDB;


-- CONTRATANTES

INSERT INTO contratante (codigo, nombre, correo)
VALUES
    ('ENT-0001', 'Camila Torres', 'camila@ejemplo.cl'),
    ('ENT-0002', 'Diego Morales', 'diego@ejemplo.cl'),
    ('ENT-0003', 'Valentina Soto', 'valentina@ejemplo.cl');


-- ORDENES

INSERT INTO orden_limpieza
    (codigo, descripcion, cantidad_visitas,
     estado, tipo, contratante_codigo)
VALUES
    ('LIM-0001', 'Limpieza de ventanas', 4,
     'Pendiente', 'Vidrios', 'ENT-0001'),

    ('LIM-0002', 'Limpieza de ventanales', 2,
     'En proceso', 'Vidrios', 'ENT-0001'),

    ('LIM-0003', 'Limpieza de sillones', 3,
     'Finalizada', 'Tapices', 'ENT-0001'),

    ('LIM-0004', 'Limpieza de sillas', 5,
     'Pendiente', 'Tapices', 'ENT-0001'),

    ('LIM-0005', 'Limpieza de vitrinas', 1,
     'Finalizada', 'Vidrios', 'ENT-0001'),

    ('LIM-0006', 'Limpieza de sofa', 2,
     'Pendiente', 'Tapices', 'ENT-0002');


-- VIDRIOS

INSERT INTO limpieza_vidrios
    (codigo, metros_cuadrados, acceso)
VALUES
    ('LIM-0001', 50, 'normal'),
    ('LIM-0002', 80, 'especial'),
    ('LIM-0005', 25, 'normal');


-- TAPICES

INSERT INTO limpieza_tapices
    (codigo, material, tratamiento)
VALUES
    ('LIM-0003', 'cuero', 'profundo'),
    ('LIM-0004', 'tela', 'normal'),
    ('LIM-0006', 'tela', 'profundo');


SELECT * FROM contratante;
SELECT * FROM orden_limpieza;
SELECT * FROM limpieza_vidrios;
SELECT * FROM limpieza_tapices;
