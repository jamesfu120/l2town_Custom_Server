<?php
require 'includes/config.php';
header('Cache-Control: no-store');
if (empty($_SESSION['account']))
{
	header('Location: index.php?view=login');
	exit;
}

require 'includes/account-menu.php';
$view = $_GET['view'] ?? 'overview';
if (!is_string($view) || !isset(ACCOUNT_VIEWS[$view]))
{
	$view = 'overview';
}

$_SESSION['accountCsrf'] ??= bin2hex(random_bytes(32));
$message = '';
$profile = null;
$characters = null;
try
{
	$db = new mysqli($server_host, $db_user_name, $db_user_password, $db_database);
	$db->set_charset('utf8mb4');
	$query = $db->prepare('SELECT login, password, email, lastactive, created_time, lastIP, accessLevel FROM accounts WHERE login = ?');
	$query->bind_param('s', $_SESSION['account']);
	$query->execute();
	$profile = $query->get_result()->fetch_assoc();
	if (!$profile || !hash_equals($profile['password'], $_SESSION['password'] ?? ''))
	{
		session_destroy();
		header('Location: index.php?view=login');
		exit;
	}

	if ($view !== 'security')
	{
		$query = $db->prepare('SELECT char_name, level, online, onlinetime, pvpkills, pkkills FROM characters WHERE account_name = ? ORDER BY level DESC, char_name');
		$query->bind_param('s', $profile['login']);
		$query->execute();
		$characters = $query->get_result()->fetch_all(MYSQLI_ASSOC);
	}
	elseif (isset($_POST['changePassword']))
	{
		$password = $_POST['password'] ?? '';
		$old = $_POST['passwordOld'] ?? '';
		if (!is_string($_POST['csrf'] ?? null) || !hash_equals($_SESSION['accountCsrf'], $_POST['csrf']))
		{
			http_response_code(403);
			$message = 'Reload the page and try again.';
		}
		elseif (!is_string($old) || !hash_equals($profile['password'], base64_encode(sha1($old, true))))
		{
			$message = 'The current password is incorrect.';
		}
		elseif (!is_string($password) || mb_strlen($password) < 4 || mb_strlen($password) > 16 || $password !== ($_POST['passwordVerify'] ?? null))
		{
			$message = 'Enter the same new password twice, using 4 to 16 characters.';
		}
		elseif ($old === $password)
		{
			$message = 'Choose a different password.';
		}
		else
		{
			$hash = base64_encode(sha1($password, true));
			$query = $db->prepare('UPDATE accounts SET password = ? WHERE login = ? AND BINARY password = ?');
			$query->bind_param('sss', $hash, $profile['login'], $profile['password']);
			$query->execute();
			if ($query->affected_rows === 1)
			{
				$_SESSION['password'] = $hash;
				session_regenerate_id(true);
				$message = 'Password updated.';
			}
			else
			{
				$message = 'Your account changed. Sign in again.';
			}
		}
	}
}
catch (mysqli_sql_exception $exception)
{
	error_log('Account dashboard: ' . $exception->getMessage());
	$message = 'Account data is temporarily unavailable. Please try again.';
}

$page = 'dashboard';
require 'includes/town-header.php';
?>
<main class="interior realm-guide"><div class="account-layout">
<?php accountMenu($view, $profile && (int) $profile['accessLevel'] === ($dashboardEditAccessLevel ?? $newsAdminLevel ?? 100)); ?>
<section class="panel account-panel"><p class="kicker">PLAYER ACCOUNT</p><h1><?= ACCOUNT_VIEWS[$view] ?></h1>
<?php if ($message !== ''): ?><p role="status"><?= htmlspecialchars($message) ?></p><?php endif; ?>
<?php if ($profile && $view === 'overview'): ?>
<?php if ($characters !== null): ?>
<dl class="account-totals"><div><dt>Characters</dt><dd><?= count($characters) ?></dd></div><div><dt>Highest level</dt><dd><?= (int) ($characters[0]['level'] ?? 0) ?: '&mdash;' ?></dd></div><div><dt>Total playtime</dt><dd><?= intdiv((int) array_sum(array_column($characters, 'onlinetime')), 3600) ?>h</dd></div></dl>
<p><a class="textlink" href="dashboard.php?view=characters">View character roster &rarr;</a></p>
<?php endif; ?>
<h2>Account details</h2><dl class="rules">
<?php foreach (['Email' => $profile['email'], 'Created' => $profile['created_time'], 'Last game login (UTC)' => $profile['lastactive'] ? gmdate('Y-m-d H:i', intdiv((int) $profile['lastactive'], 1000)) : 'No login recorded', 'Last IP' => $profile['lastIP']] as $label => $value): ?>
<div><dt><?= $label ?></dt><dd><?= htmlspecialchars($value ?: 'Not recorded') ?></dd></div>
<?php endforeach; ?></dl>
<?php elseif ($view === 'characters' && $characters !== null): ?>
<?php if (!$characters): ?><p>This account has no characters yet. Create your first character in the game.</p><a class="textlink" href="download.php">Get the game client</a><?php endif; ?>
<?php foreach ($characters as $character): ?>
<article class="roster-entry"><header><h2><?= htmlspecialchars($character['char_name']) ?></h2><span><?= (int) $character['online'] ? 'Online' : 'Offline' ?></span></header>
<p>Level <?= (int) $character['level'] ?> &middot; <?= intdiv((int) $character['onlinetime'], 3600) ?>h <?= intdiv((int) $character['onlinetime'] % 3600, 60) ?>m played</p>
<p>PvP kills <b><?= (int) $character['pvpkills'] ?></b> &middot; PK kills <b><?= (int) $character['pkkills'] ?></b></p></article>
<?php endforeach; ?>
<?php elseif ($profile && $view === 'security'): ?>
<h2>Change password</h2><form method="post"><input type="hidden" name="csrf" value="<?= $_SESSION['accountCsrf'] ?>">
<label>Current password<input type="password" name="passwordOld" autocomplete="current-password" required></label>
<label>New password<input type="password" name="password" minlength="4" maxlength="16" autocomplete="new-password" required></label>
<label>Confirm new password<input type="password" name="passwordVerify" autocomplete="new-password" required></label>
<button class="button primary" name="changePassword">Change password</button></form>
<?php endif; ?></section></div></main>
<?php require 'includes/town-footer.php'; ?>
