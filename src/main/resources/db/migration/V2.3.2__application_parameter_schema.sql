-- =============================================================================
-- PROYECTO TECNOLÓGICO: PaseaPe (Lima 2026)
-- SPRINT 4: MIGRACIÓN V2.3.2 (PARÁMETROS DE APLICACIÓN / CÓDIGO ADMINISTRADOR)
-- Motor: MySQL 8 (Aiven Cloud Managed / Local) | Base de datos: paseape_db
-- =============================================================================

CREATE TABLE IF NOT EXISTS `paseape_db`.`application_parameter` (
    `id`              INT            NOT NULL AUTO_INCREMENT,
    `uuid`            CHAR(36)       NOT NULL,
    `name`            VARCHAR(50)    NULL,
    `description`     VARCHAR(100)   NULL,
    `min_value`       DECIMAL(16, 4) NULL,
    `default_value`   DECIMAL(16, 4) NULL,
    `max_value`       DECIMAL(16, 4) NULL,
    `estado`          INT            NOT NULL DEFAULT 1,
    `creado_por`      VARCHAR(100)   NOT NULL,
    `creado_el`       DATETIME       NOT NULL,
    `actualizado_por` VARCHAR(100)   NULL,
    `actualizado_el`  DATETIME       NULL,
    PRIMARY KEY (`id`),
    UNIQUE INDEX `uuid_app_param_unq` (`uuid` ASC),
    UNIQUE INDEX `name_app_param_unq` (`name` ASC)
) ENGINE = InnoDB DEFAULT CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

INSERT INTO `paseape_db`.`application_parameter` (
    `uuid`, `name`, `description`, `min_value`, `default_value`, `max_value`, `estado`, `creado_por`, `creado_el`
) VALUES (
    paseape_db.uuid_v4(), 'admin_code', 'admin123456', NULL, NULL, NULL, 1, 'ADMIN', NOW()
)
ON DUPLICATE KEY UPDATE
    `estado` = VALUES(`estado`);
