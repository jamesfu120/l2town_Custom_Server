<?php
$brandName ??= 'Realm';
$brandSubtitle ??= '';
$brandCrest ??= 'favicons/castle-shield.svg';
$siteFavicon ??= 'favicons/castle-shield.svg';
$discordInvite ??= 'https://discord.gg/YOUR_INVITE_CODE';
$brandTitle = htmlspecialchars(trim($brandName . ' ' . $brandSubtitle));

function icon(string $name): string
{
	return '<svg class="icon" aria-hidden="true" viewBox="0 0 24 24"><use href="#icon-' . $name . '"/></svg>';
}
?>
<!doctype html>
<html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title><?= $brandTitle ?> | <?= ['index'=>'Season overview','download'=>'Downloads','dashboard'=>'Account dashboard','news'=>'Manage news','rules'=>'Server rules','information'=>'Manage information'][$page] ?></title><link rel="icon" href="<?= htmlspecialchars($siteFavicon) ?>"><link rel="stylesheet" href="css/style.css?v=realm4"></head><body>
<svg xmlns="http://www.w3.org/2000/svg" class="symbols" aria-hidden="true"><defs>
<symbol id="icon-swords" viewBox="0 0 24 24"><path d="m3 3 4 1 13 14-2 2L4 7zM14 18l4-4M4 20l4-4m-2-2 4 4m5-9 3-5 3-1-1 4-4 4"/></symbol>
<symbol id="icon-user" viewBox="0 0 24 24"><circle cx="12" cy="8" r="3.5"/><path d="M5 21v-2a7 7 0 0 1 14 0v2"/></symbol>
<symbol id="icon-download" viewBox="0 0 24 24"><path d="M12 3v12m-5-5 5 5 5-5M4 15v5h16v-5"/></symbol>
<symbol id="icon-chat" viewBox="0 0 24 24"><path d="M3 4h15v11H9l-5 4v-4H3zM20 9h2v11h-3v2l-4-2h-4v-2"/></symbol>
<symbol id="icon-pin" viewBox="0 0 24 24"><path d="M19 10c0 5-7 11-7 11S5 15 5 10a7 7 0 0 1 14 0z"/><circle cx="12" cy="10" r="2"/></symbol>
</defs></svg>
<header class="mast"><div class="wrap bar"><a class="brand" href="index.php" aria-label="<?= $brandTitle ?> home"><?php if ($brandCrest !== ''): ?><img class="crest" src="<?= htmlspecialchars($brandCrest) ?>" alt=""><?php endif; ?><span><?= htmlspecialchars($brandName) ?><?php if ($brandSubtitle !== ''): ?><small><?= htmlspecialchars($brandSubtitle) ?></small><?php endif; ?></span></a>
<nav aria-label="Main navigation"><a href="index.php?view=rules">Information</a><a href="server-rules.php" <?= $page === 'rules' ? 'aria-current="page"' : '' ?>>Rules</a><a href="download.php">Downloads</a><a href="<?= htmlspecialchars($discordInvite) ?>">Discord</a></nav>
<a class="account" href="<?= empty($_SESSION['account']) ? 'index.php?view=login' : 'dashboard.php' ?>"><?= icon('user') ?> <?= empty($_SESSION['account']) ? 'Account' : 'My account' ?></a></div></header>
