-- =====================================================================
-- AgroRuta360 · Módulo de pedidos de transporte
-- Script de creación de la base de datos (MySQL 8.0)
-- Evidencia GA7-220501096-AA2-EV01 · Laura Valentina Cortés Manrique
-- =====================================================================

CREATE DATABASE IF NOT EXISTS agroruta360
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;

USE agroruta360;

DROP TABLE IF EXISTS pedidos;
DROP TABLE IF EXISTS productos;
DROP TABLE IF EXISTS usuarios;

CREATE TABLE usuarios (
    id_usuario       BIGINT        NOT NULL AUTO_INCREMENT,
    nombre_completo  VARCHAR(120)  NOT NULL,
    correo           VARCHAR(120)  NOT NULL,
    rol              VARCHAR(15)   NOT NULL,
    municipio        VARCHAR(60)   NOT NULL,
    CONSTRAINT pk_usuarios PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuarios_correo UNIQUE (correo),
    CONSTRAINT chk_usuarios_rol CHECK (rol IN ('PRODUCTOR', 'TRANSPORTADOR', 'COMPRADOR', 'COORDINADOR'))
);

CREATE TABLE productos (
    id_producto           BIGINT         NOT NULL AUTO_INCREMENT,
    codigo                VARCHAR(10)    NOT NULL,
    nombre                VARCHAR(80)    NOT NULL,
    categoria             VARCHAR(40)    NOT NULL,
    precio_referencia_kg  DECIMAL(12, 2) NOT NULL,
    CONSTRAINT pk_productos PRIMARY KEY (id_producto),
    CONSTRAINT uq_productos_codigo UNIQUE (codigo),
    CONSTRAINT chk_productos_precio CHECK (precio_referencia_kg > 0)
);

CREATE TABLE pedidos (
    id_pedido          BIGINT         NOT NULL AUTO_INCREMENT,
    codigo             VARCHAR(15)    NOT NULL,
    id_productor       BIGINT         NOT NULL,
    id_comprador       BIGINT         NOT NULL,
    id_producto        BIGINT         NOT NULL,
    cantidad_kg        DECIMAL(10, 2) NOT NULL,
    precio_kg          DECIMAL(12, 2) NOT NULL,
    municipio_origen   VARCHAR(60)    NOT NULL,
    municipio_destino  VARCHAR(60)    NOT NULL,
    fecha_recogida     DATE           NOT NULL,
    estado             VARCHAR(12)    NOT NULL DEFAULT 'PENDIENTE',
    fecha_creacion     TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_pedidos PRIMARY KEY (id_pedido),
    CONSTRAINT uq_pedidos_codigo UNIQUE (codigo),
    CONSTRAINT fk_pedidos_productor FOREIGN KEY (id_productor) REFERENCES usuarios (id_usuario),
    CONSTRAINT fk_pedidos_comprador FOREIGN KEY (id_comprador) REFERENCES usuarios (id_usuario),
    CONSTRAINT fk_pedidos_productos FOREIGN KEY (id_producto) REFERENCES productos (id_producto),
    CONSTRAINT chk_pedidos_cantidad CHECK (cantidad_kg > 0),
    CONSTRAINT chk_pedidos_precio CHECK (precio_kg > 0),
    CONSTRAINT chk_pedidos_estado
        CHECK (estado IN ('PENDIENTE', 'ASIGNADO', 'EN_RUTA', 'ENTREGADO', 'CANCELADO'))
);

CREATE INDEX ix_pedidos_estado ON pedidos (estado);
