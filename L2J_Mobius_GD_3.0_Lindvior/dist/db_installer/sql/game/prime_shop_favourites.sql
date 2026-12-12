CREATE TABLE IF NOT EXISTS `prime_shop_favourites` (
  `charId` INT UNSIGNED NOT NULL DEFAULT 0,
  `productId` INT NOT NULL DEFAULT 0,
  `addedFavouriteTime` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP
) DEFAULT CHARSET=latin1 COLLATE=latin1_general_ci;