CREATE TABLE IF NOT EXISTS `world_statistics` (
  `id` INT UNSIGNED NOT NULL DEFAULT 0,
  `id_type` TINYINT UNSIGNED NOT NULL DEFAULT 0,
  `stat_type` INT UNSIGNED NOT NULL DEFAULT 0,
  `param` INT UNSIGNED NOT NULL DEFAULT 0,
  `month` INT UNSIGNED NOT NULL DEFAULT 0,
  `value` BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`,`id_type`,`stat_type`,`param`,`month`),
  KEY `ranking` (`id_type`,`stat_type`,`param`,`month`)
) DEFAULT CHARSET=latin1 COLLATE=latin1_general_ci;
