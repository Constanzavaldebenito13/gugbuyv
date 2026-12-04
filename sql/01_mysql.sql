-- =====================================================================
-- Fonda San Belarmino · Proyecto de referencia EFT DSY1102
-- Script de creación para MySQL 8 (también funciona en MariaDB 10.6+)
--
-- [IE 3.2.1] Modelo relacional normalizado hasta 3FN.
--   proveedor (1) ──< bebida (N)              relación uno a muchos (C4)
--   bebida (1) ──1 bebida_alcoholica          datos propios de cada subtipo
--   bebida (1) ──1 bebida_sin_alcohol         (herencia: tabla por subclase)
--
-- Ejecutar como administrador (root):
--   mysql -u root -p < sql/01_mysql.sql
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS fonda_san_belarmino;
CREATE DATABASE fonda_san_belarmino CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE fonda_san_belarmino;

-- Usuario propio de la aplicación (los datos coinciden con ConexionBD.java)
CREATE USER IF NOT EXISTS 'fonda_app'@'localhost' IDENTIFIED BY 'Fonda.2026';
GRANT SELECT, INSERT, UPDATE, DELETE ON fonda_san_belarmino.* TO 'fonda_app'@'localhost';
FLUSH PRIVILEGES;

-- ---------------------------------------------------------------------
-- Entidad relacionada (C4)
-- ---------------------------------------------------------------------
CREATE TABLE proveedor (
    id      INT          NOT NULL AUTO_INCREMENT,
    nombre  VARCHAR(60)  NOT NULL,
    comuna  VARCHAR(40)  NOT NULL,
    CONSTRAINT pk_proveedor PRIMARY KEY (id),
    CONSTRAINT uq_proveedor_nombre UNIQUE (nombre)
);

-- ---------------------------------------------------------------------
-- Elemento principal: datos comunes de toda bebida (C1, C5, C6)
-- ---------------------------------------------------------------------
CREATE TABLE bebida (
    codigo        CHAR(8)      NOT NULL,              -- FSB-0001 (C5)
    nombre        VARCHAR(40)  NOT NULL,
    volumen_ml    INT          NOT NULL,
    stock         INT          NOT NULL,
    estado        VARCHAR(10)  NOT NULL DEFAULT 'EN_BODEGA',  -- (C6)
    tipo          VARCHAR(11)  NOT NULL,              -- discriminador del subtipo
    proveedor_id  INT          NOT NULL,
    CONSTRAINT pk_bebida PRIMARY KEY (codigo),
    CONSTRAINT fk_bebida_proveedor FOREIGN KEY (proveedor_id) REFERENCES proveedor (id),
    CONSTRAINT ck_bebida_codigo  CHECK (codigo REGEXP '^FSB-[0-9]{4}$'),
    CONSTRAINT ck_bebida_volumen CHECK (volumen_ml BETWEEN 100 AND 3000),
    CONSTRAINT ck_bebida_stock   CHECK (stock BETWEEN 0 AND 999),
    CONSTRAINT ck_bebida_estado  CHECK (estado IN ('EN_BODEGA', 'EN_BARRA', 'AGOTADA')),
    CONSTRAINT ck_bebida_tipo    CHECK (tipo IN ('ALCOHOLICA', 'SIN_ALCOHOL'))
);

-- ---------------------------------------------------------------------
-- Datos propios de cada tipo. La PK es también FK a bebida (relación 1 a 1).
-- ON DELETE CASCADE: al borrar la bebida se borran sus datos propios.
-- ---------------------------------------------------------------------
CREATE TABLE bebida_alcoholica (
    codigo             CHAR(8)       NOT NULL,
    grados_alcohol     DECIMAL(4,1)  NOT NULL,
    certificada        BOOLEAN       NOT NULL DEFAULT FALSE,
    venta_restringida  BOOLEAN       NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_bebida_alcoholica PRIMARY KEY (codigo),
    CONSTRAINT fk_alcoholica_bebida FOREIGN KEY (codigo) REFERENCES bebida (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_alcoholica_grados CHECK (grados_alcohol BETWEEN 0.5 AND 45)
);

CREATE TABLE bebida_sin_alcohol (
    codigo            CHAR(8)  NOT NULL,
    azucar_por_litro  INT      NOT NULL,
    con_hielo         BOOLEAN  NOT NULL DEFAULT FALSE,
    CONSTRAINT pk_bebida_sin_alcohol PRIMARY KEY (codigo),
    CONSTRAINT fk_sin_alcohol_bebida FOREIGN KEY (codigo) REFERENCES bebida (codigo) ON DELETE CASCADE,
    CONSTRAINT ck_sin_alcohol_azucar CHECK (azucar_por_litro BETWEEN 0 AND 200)
);

-- ---------------------------------------------------------------------
-- Datos de prueba ficticios (C8)
-- ---------------------------------------------------------------------
INSERT INTO proveedor (id, nombre, comuna) VALUES
    (1, 'Viña Los Aromos',     'Pirque'),
    (2, 'Chichería El Huaso',  'Curacaví'),
    (3, 'Dulces Doña Rosa',    'Lampa');

INSERT INTO bebida (codigo, nombre, volumen_ml, stock, estado, tipo, proveedor_id) VALUES
    ('FSB-0001', 'Chicha de Curacaví', 1000, 40, 'EN_BARRA',  'ALCOHOLICA',  2),
    ('FSB-0002', 'Pisco Sour',          500, 25, 'EN_BARRA',  'ALCOHOLICA',  1),
    ('FSB-0003', 'Terremoto',           500, 30, 'EN_BODEGA', 'ALCOHOLICA',  1),
    ('FSB-0004', 'Mote con Huesillo',   400, 50, 'EN_BARRA',  'SIN_ALCOHOL', 3),
    ('FSB-0005', 'Chicha sin alcohol', 1000, 60, 'EN_BODEGA', 'SIN_ALCOHOL', 2),
    ('FSB-0006', 'Jugo de Murta',       300,  0, 'AGOTADA',   'SIN_ALCOHOL', 3);

INSERT INTO bebida_alcoholica (codigo, grados_alcohol, certificada, venta_restringida) VALUES
    ('FSB-0001', 12.0, FALSE, TRUE),
    ('FSB-0002', 18.0, TRUE,  FALSE),
    ('FSB-0003',  9.5, TRUE,  FALSE);

INSERT INTO bebida_sin_alcohol (codigo, azucar_por_litro, con_hielo) VALUES
    ('FSB-0004', 70, TRUE),
    ('FSB-0005', 95, FALSE),
    ('FSB-0006', 60, FALSE);

-- Consulta de verificación: misma consulta que usa BebidaDaoMySQL.listar()
SELECT b.codigo, b.nombre, b.tipo, b.estado, p.nombre AS proveedor,
       a.grados_alcohol, s.azucar_por_litro
FROM bebida b
JOIN proveedor p ON p.id = b.proveedor_id
LEFT JOIN bebida_alcoholica a ON a.codigo = b.codigo
LEFT JOIN bebida_sin_alcohol s ON s.codigo = b.codigo
ORDER BY b.codigo;
