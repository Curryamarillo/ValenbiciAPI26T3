-- ============================================================
-- Script SQL para Tarea 3 - ValenbiciAPI26T3
-- Ejecutar en MySQL Workbench antes de lanzar la aplicación
-- ============================================================

-- 1. Crear el schema (base de datos)
CREATE SCHEMA IF NOT EXISTS valenbicibd
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE valenbicibd;

-- 2. Crear la tabla historico
CREATE TABLE IF NOT EXISTS historico (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    estacion_id        INT             NOT NULL,
    direccion          VARCHAR(255),
    bicis_disponibles  INT             NOT NULL,
    anclajes_libres    INT             NOT NULL,
    estado_operativo   BOOLEAN         NOT NULL,
    fecha_registro     TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    ubicación          POINT
);

-- 3. (Opcional) Verificar la tabla creada
DESCRIBE historico;

-- ============================================================
-- Para consultar los datos insertados:
-- SELECT * FROM valenbicibd.historico;
-- ============================================================
