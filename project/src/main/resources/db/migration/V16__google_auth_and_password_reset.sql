ALTER TABLE `khachhang`
    ADD COLUMN `auth_provider` VARCHAR(30) NOT NULL DEFAULT 'LOCAL',
    ADD COLUMN `google_id` VARCHAR(255) NULL;

CREATE TABLE `password_reset_tokens` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `kh_id` INT NOT NULL,
    `token` VARCHAR(128) NOT NULL,
    `otp_code` VARCHAR(10) NOT NULL,
    `expires_at` TIMESTAMP NOT NULL,
    `used` BOOLEAN NOT NULL DEFAULT FALSE,
    `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_password_reset_token` (`token`),
    KEY `idx_password_reset_kh_id` (`kh_id`),
    CONSTRAINT `fk_password_reset_khachhang`
        FOREIGN KEY (`kh_id`) REFERENCES `khachhang` (`kh_id`)
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_general_ci;
