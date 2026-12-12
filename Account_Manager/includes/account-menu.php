<?php
const ACCOUNT_VIEWS = ['overview' => 'Overview', 'characters' => 'My characters', 'security' => 'Account security'];

function accountMenu(string $view, bool $isAdmin): void
{
?>
<nav class="account-menu" aria-label="Player account"><strong><?= htmlspecialchars($_SESSION['account']) ?></strong>
<?php foreach (ACCOUNT_VIEWS as $key => $title): ?>
<a href="dashboard.php?view=<?= $key ?>" <?= $view === $key ? 'aria-current="page"' : '' ?>><?= $title ?></a>
<?php endforeach; ?>
<?php if ($isAdmin): ?><a href="manage-news.php" <?= $view === 'news' ? 'aria-current="page"' : '' ?>>Manage news</a>
<a href="manage-information.php" <?= $view === 'information' ? 'aria-current="page"' : '' ?>>Manage information</a>
<a href="server-rules.php?manage=1" <?= $view === 'rules' ? 'aria-current="page"' : '' ?>>Manage rules</a>
<a href="download.php?manage=1" <?= $view === 'downloads' ? 'aria-current="page"' : '' ?>>Manage downloads</a><?php endif; ?>
<a href="logout.php">Log out</a></nav>
<?php
}
