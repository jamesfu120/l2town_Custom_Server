<?php
$sender = $CONFIG['emailaddress'] ?: ini_get('sendmail_from');
$host = parse_url($siteURL, PHP_URL_HOST);
if (!$sender && is_string($host) && str_contains($host, '.') && !filter_var($host, FILTER_VALIDATE_IP))
{
	$sender = 'no-reply@' . $host;
}

$recoveryAvailable = filter_var($sender, FILTER_VALIDATE_EMAIL) !== false;
if (isset($_POST['forgot']) && $recoveryAvailable)
{
	$error = 'If the account and email match, check your inbox for a password reset link.';
	try
	{
		$db = new mysqli($server_host, $db_user_name, $db_user_password, $db_database);
		$db->query('CREATE TABLE IF NOT EXISTS web_password_resets (login VARBINARY(180) PRIMARY KEY, token BINARY(32) NOT NULL UNIQUE, account_state BINARY(32) NOT NULL, issued BIGINT NOT NULL) ENGINE=InnoDB');
		$db->begin_transaction();
		$query = $db->prepare('SELECT login, email, password FROM accounts WHERE login = ? AND email = ? FOR UPDATE');
		$query->bind_param('ss', $_POST['username'], $_POST['email']);
		$query->execute();
		$row = $query->get_result()->fetch_assoc();
		$send = false;
		if ($row && filter_var($row['email'], FILTER_VALIDATE_EMAIL))
		{
			$query = $db->prepare('SELECT issued FROM web_password_resets WHERE login = ?');
			$query->bind_param('s', $row['login']);
			$query->execute();
			$previous = $query->get_result()->fetch_assoc();
			if (!$previous || time() - (int) $previous['issued'] >= 60)
			{
				$token = bin2hex(random_bytes(32));
				$digest = hash('sha256', $token, true);
				$state = hash('sha256', $row['password'] . ':' . $row['email'], true);
				$query = $db->prepare('REPLACE INTO web_password_resets (login, token, account_state, issued) VALUES (?, ?, ?, UNIX_TIMESTAMP())');
				$query->bind_param('sss', $row['login'], $digest, $state);
				$query->execute();
				$send = true;
			}
		}

		$db->commit();
		if ($send)
		{
			$link = rtrim($siteURL, '/') . '/reset-password.php#' . $token;
			$transport = $mailTransport ?? 'auto';
			$sent = false;
			if ($transport !== 'direct' && function_exists('mail'))
			{
				$sent = mail($row['email'], 'Reset your account password', "Choose a new password within 30 minutes:\r\n\r\n" . $link . "\r\n\r\nIf you did not request this, you can ignore this email.", ['From' => $sender]);
			}

			if (!$sent && ($transport === 'auto' || $transport === 'direct'))
			{
				require_once __DIR__ . '/direct-mail.php';
				$sent = \RealmMail\sendResetEmail($sender, $row['email'], $link);
			}

			if (!$sent)
			{
				error_log('Password reset email transport failed.');
				$query = $db->prepare('DELETE FROM web_password_resets WHERE token = ?');
				$query->bind_param('s', $digest);
				$query->execute();
			}
		}
	}
	catch (mysqli_sql_exception $exception)
	{
		error_log('Password reset request: ' . $exception->getMessage());
	}
}
