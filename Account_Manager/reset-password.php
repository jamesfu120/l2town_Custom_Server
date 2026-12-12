<?php
require 'includes/config.php';
header('Cache-Control: no-store');
header('Referrer-Policy: no-referrer');
$message = '';
$complete = false;
if ($_SERVER['REQUEST_METHOD'] === 'POST')
{
	$token = $_POST['token'] ?? '';
	$password = $_POST['password'] ?? '';
	$message = 'This link has expired or has already been used. Request another reset email.';
	if (!is_string($password) || mb_strlen($password) < 4 || mb_strlen($password) > 16 || $password !== ($_POST['confirm'] ?? null))
	{
		$message = 'Enter the same new password twice, using 4 to 16 characters.';
	}
	elseif (is_string($token) && preg_match('/^[0-9a-f]{64}$/D', $token))
	{
		try
		{
			$db = new mysqli($server_host, $db_user_name, $db_user_password, $db_database);
			$db->begin_transaction();
			$digest = hash('sha256', $token, true);
			$query = $db->prepare('SELECT login, account_state FROM web_password_resets WHERE token = ? AND issued > UNIX_TIMESTAMP() - 1800 FOR UPDATE');
			$query->bind_param('s', $digest);
			$query->execute();
			$reset = $query->get_result()->fetch_assoc();
			if ($reset)
			{
				$query = $db->prepare('UPDATE accounts SET password = ? WHERE login = ? AND UNHEX(SHA2(CONCAT(password, CHAR(58), email), 256)) = ?');
				$hash = base64_encode(sha1($password, true));
				$query->bind_param('sss', $hash, $reset['login'], $reset['account_state']);
				$query->execute();
				$changed = $query->affected_rows === 1;
				if ($changed)
				{
					$query = $db->prepare('DELETE FROM web_password_resets WHERE token = ?');
					$query->bind_param('s', $digest);
					$query->execute();
				}
				else
				{
					$message = 'Choose a different password or request a fresh link.';
				}
			}

			$db->commit();
			$complete = !empty($changed);
		}
		catch (mysqli_sql_exception $exception)
		{
			error_log('Password reset redemption: ' . $exception->getMessage());
			$message = 'Unable to reset the password. Please try again.';
		}
	}
}

$page = 'dashboard';
require 'includes/town-header.php';
?>
<main class="interior realm-guide"><section class="panel"><h1>Reset password</h1>
<?php if ($complete): ?><p>Your password has been updated.</p><a class="textlink" href="index.php?view=login">Log in</a>
<?php else: ?>
<?php if ($message): ?><p role="status"><?= htmlspecialchars($message) ?></p><?php endif; ?>
<form method="post"><input type="hidden" id="reset-token" name="token" value="<?= htmlspecialchars(is_string($_POST['token'] ?? '') ? ($_POST['token'] ?? '') : '') ?>">
<label>New password<input name="password" type="password" minlength="4" maxlength="16" autocomplete="new-password" required></label>
<label>Confirm password<input name="confirm" type="password" minlength="4" maxlength="16" autocomplete="new-password" required></label>
<button class="button primary">Reset password</button></form><p><a class="textlink" href="index.php?view=forgot">Request another reset email</a></p>
<script>if (/^#[a-f0-9]{64}$/.test(location.hash)) { document.getElementById('reset-token').value = location.hash.slice(1); history.replaceState(null, '', location.pathname); }</script>
<?php endif; ?></section></main>
<?php require 'includes/town-footer.php'; ?>
