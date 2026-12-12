<?php
include 'includes/config.php';
$error = "";

if (isset($_POST['register']))
{
	try
	{
		$conn = new mysqli($server_host, $db_user_name, $db_user_password, $db_database);
		
		// Check connection
		if (mysqli_connect_errno())
		{
			error_log('MySQL connection error: ' . mysqli_connect_error());
			$error = "Cannot connect to the database. Please try again later.";
		}
		else
		{
			$account	= mysqli_real_escape_string($conn, $_POST['username']);
			$password	= base64_encode(sha1($_POST['password'], true));
			$email		= mysqli_real_escape_string($conn, $_POST['email']);
			
			if ($_POST['password'] != $_POST['passwordVerify'])
			{
				$error .= "Password does not match.<br>";
			}
			
			if (mb_strlen($account) < 4 || mb_strlen($account) > 14)
			{
				$error .= "Account length must be 4 to 14 characters long.";
			}
			
			if (mb_strlen($_POST['password']) < 4 || mb_strlen($_POST['password']) > 16)
			{
				$error .= "Password length must be 4 to 16 characters long.";
			}
			
			if (mb_strlen($email) < 7 || mb_strlen($email) > 100)
			{
				$error .= "Email length must be 7 to 100 characters long.";
			}
			
			$sql	= "SELECT `login` FROM `accounts` WHERE `login`='" . $account . "'";
			$result	= $conn->query($sql);
			
			if ($result && $result->num_rows != 0)
			{
				$error .= "Account already exists.<br>";
			}
			
			if (empty($error))
			{
				// Get client IP, handling proxies and IPv6.
				if (!empty($_SERVER['HTTP_CLIENT_IP']))
				{
					$lastIP = $_SERVER['HTTP_CLIENT_IP'];
				}
				elseif (!empty($_SERVER['HTTP_X_FORWARDED_FOR']))
				{
					// Extract only the first IP from comma-separated list.
					$lastIP = $_SERVER['HTTP_X_FORWARDED_FOR'];
					if (strpos($lastIP, ',') !== false)
					{
						$lastIP = trim(explode(',', $lastIP)[0]);
					}
				}
				elseif (!empty($_SERVER['REMOTE_ADDR']))
				{
					$lastIP = $_SERVER['REMOTE_ADDR'];
				}
				else
				{
					$lastIP = '0.0.0.0';
				}
				
				// Sanitize IP: trim whitespace.
				$lastIP = trim($lastIP);
				
				// Convert IPv4-mapped IPv6 addresses (e.g. "::ffff:192.168.1.1") to plain IPv4.
				if (preg_match('/^::ffff:(\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3})$/i', $lastIP, $matches))
				{
					$lastIP = $matches[1];
				}
				
				// Truncate to 15 chars to fit the database CHAR(15) column.
				$lastIP = substr($lastIP, 0, 15);
				
				$lastIP		= mysqli_real_escape_string($conn, $lastIP);
				$sqlregister	= "INSERT INTO `accounts` (`login`, `password`, `email`, `lastIP`) VALUES ('" . $account . "','" . $password . "','" . $email . "','" . $lastIP . "')";
				
				if ($conn->query($sqlregister) === TRUE)
				{
					$error = "Account created!";
					header("refresh:2;url=index.php?view=login");
				}
				else
				{
					error_log('Registration SQL error: ' . $conn->error);
					$error = "Something went wrong. Please try again.";
				}
			}
			
			$conn->close();
		}
	}
	catch (\Exception $e)
	{
		error_log('Registration error: ' . $e->getMessage());
		$error = "Something went wrong. Please try again.";
	}
}

if (isset($_POST['login']))
{
	try
	{
		$conn = new mysqli($server_host, $db_user_name, $db_user_password, $db_database);
		
		// Check connection
		if (mysqli_connect_errno())
		{
			error_log('MySQL connection error: ' . mysqli_connect_error());
			$error = "Cannot connect to the database. Please try again later.";
		}
		else
		{
			$account	= mysqli_real_escape_string($conn, $_POST['username']);
			$password	= base64_encode(sha1($_POST['password'], true));
			
			if ($account == '')
			{
				$error = 'Enter account';
			}
			
			if ($password == '')
			{
				$error = 'Enter password';
			}
			
			$sql	= "SELECT * FROM `accounts` WHERE `login`='" . $account . "'";
			$result	= $conn->query($sql);
			
			if ($result && $result->num_rows > 0)
			{
				while ($row = $result->fetch_assoc())
				{
					if ($password == $row['password'])
					{
						session_regenerate_id(true);
						$_SESSION['account']	= $row['login'];
						$_SESSION['password']	= $password;
						$error					= "You are connected. Redirecting . . .";
						header("refresh:1;url=dashboard.php");
					}
					else
					{
						$error = 'Password does not match.';
					}
				}
			}
			else
			{
				$error = 'Account does not exist. <a href="index.php?view=register">Create one.</a>';
			}
			
			$conn->close();
		}
	}
	catch (\Exception $e)
	{
		error_log('Login error: ' . $e->getMessage());
		$error = "Something went wrong. Please try again.";
	}
}

require 'includes/password-reset-request.php';

$page = 'index';
require 'includes/town-header.php';
?>
<?php
$view = $_GET['view'] ?? '';
foreach (['login', 'register', 'forgot'] as $action)
{
	if (isset($_POST[$action]))
	{
		$view = $action;
		break;
	}
}
if (in_array($view, ['login', 'register', 'forgot'], true)):
	$titles = ['login' => 'Log in', 'register' => 'Create an account', 'forgot' => 'Restore password'];
?>
<main class="interior"><section class="panel"><a class="back" href="index.php">&larr; Season overview</a><p class="kicker">PLAYER ACCOUNT</p><h1><?= $titles[$view] ?></h1>
<?php if ($view === 'forgot' && !$recoveryAvailable): ?><p>Email recovery is unavailable. Contact the server administrator to recover your account.</p>
<?php else: ?><form method="post"><label>Account name<input type="text" name="username" autocomplete="username" <?= $view === 'register' ? 'minlength="4" maxlength="14"' : '' ?> value="<?= htmlspecialchars($_POST['username'] ?? '') ?>" required></label>
<?php if ($view !== 'login'): ?><label>Email address<input type="email" name="email" autocomplete="email" value="<?= htmlspecialchars($_POST['email'] ?? '') ?>" required></label><?php endif; ?>
<?php if ($view !== 'forgot'): ?><label>Password<input type="password" name="password" <?= $view === 'register' ? 'minlength="4" maxlength="16" autocomplete="new-password"' : 'autocomplete="current-password"' ?> required></label><?php endif; ?>
<?php if ($view === 'register'): ?><label>Confirm password<input type="password" name="passwordVerify" autocomplete="new-password" required></label><?php endif; ?>
<button class="button primary" name="<?= $view ?>"><?= $titles[$view] ?></button></form><?php endif; ?>
<?php if ($error): ?><p role="status"><?= $error ?></p><?php endif; ?>
<div class="formlinks"><?php foreach ($titles as $route => $title): ?><?php if ($route !== $view): ?><a href="index.php?view=<?= $route ?>"><?= $title ?></a><?php endif; ?><?php endforeach; ?></div></section></main>
<?php elseif ($view === 'rules' || $view === 'siege'):
require 'includes/information-store.php';
$pages = informationPages(file_get_contents(__DIR__ . '/storage/information.json'), $serverDetails);
$values = ['{{Item drops}}' => $dropRate ?? ''];
foreach ($serverDetails as $name => $value)
{
	$values['{{' . $name . '}}'] = $value;
}
?>
<main class="interior realm-guide"><section class="panel">
<?php foreach ($pages[$view] as $id => [$type, $heading, $detail]): ?>
<?php if ($type === 'title'): ?><h1 id="<?= htmlspecialchars($id) ?>"><?= htmlspecialchars($heading) ?></h1>
<?php elseif ($type === 'label'): ?><p class="kicker" id="<?= htmlspecialchars($id) ?>"><?= htmlspecialchars($heading) ?></p>
<?php elseif ($type === 'link'): ?><p id="<?= htmlspecialchars($id) ?>"><a class="textlink" href="<?= htmlspecialchars($detail) ?>"><?= htmlspecialchars($heading) ?> &rarr;</a></p>
<?php elseif ($type === 'fact'): $value = strtr($detail, $values); if ($value !== ''): ?><dl class="rules" id="<?= htmlspecialchars($id) ?>"><div><dt><?= htmlspecialchars($heading) ?></dt><dd><?= htmlspecialchars($value) ?></dd></div></dl><?php endif; ?>
<?php elseif ($type === 'section'): ?><section class="guide-topic" id="<?= htmlspecialchars($id) ?>"><h2><?= htmlspecialchars($heading) ?></h2><?php if ($detail !== ''): ?><p><?= nl2br(htmlspecialchars($detail)) ?></p><?php endif; ?></section>
<?php elseif ($type === 'milestone'): ?><p id="<?= htmlspecialchars($id) ?>"><strong><?= htmlspecialchars($heading) ?></strong><br><?= nl2br(htmlspecialchars($detail)) ?></p>
<?php else: ?><p id="<?= htmlspecialchars($id) ?>"><?= nl2br(htmlspecialchars($heading)) ?></p><?php endif; ?>
<?php endforeach; ?>
</section></main>
<?php else: ?>
<main class="realm-home">
<section class="town"><div class="wrap hero-content">
<p class="realm-type"><?= htmlspecialchars($seasonLabel ?? 'Seasonal realm') ?></p>
<h1><?= htmlspecialchars($brandName) ?></h1>
<p class="chronicle"><?= htmlspecialchars($serverDetails['Chronicle'] ?? '') ?><?php if (!empty($serverDetails['Experience'])): ?> <?php if (!empty($serverDetails['Chronicle'])): ?><i>/</i><?php endif; ?> <?= htmlspecialchars($serverDetails['Experience']) ?> rates<?php endif; ?></p>
<?php if (!empty($openingLabel)): ?><p class="opening"><svg class="icon" aria-hidden="true" viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="16" rx="2"/><path d="M3 10h18M7 3v4m10-4v4"/></svg><?= htmlspecialchars($openingLabel) ?></p><?php endif; ?>
<div class="actions"><a class="button primary" href="<?= empty($_SESSION['account']) ? 'index.php?view=register' : 'download.php' ?>">Start playing</a><a class="button secondary" href="index.php?view=rules">Server guide</a></div>
</div></section>
<div class="home-body">
<div class="wrap home-columns"><div>
<?php require_once 'includes/news-store.php'; ?>
<?php foreach (['news' => 'Server news', 'records' => 'Realm records'] as $section => $heading): ?>
<?php
try
{
	$entries = readNews(__DIR__ . ($section === 'news' ? '/storage/news.json' : '/storage/realm-records.json'));
}
catch (Throwable $e)
{
	error_log('Publication read failed: ' . $e->getMessage());
	$entries = null;
}

if ($section === 'records' && !$entries)
{
	continue;
}
?>
<section class="publication-list" id="<?= $section ?>"><h2><?= $heading ?></h2>
<?php foreach ($entries ?? [] as [$published, $headline, $story, $linkLabel, $link]): ?>
<details class="news-post"><summary>
<time datetime="<?= htmlspecialchars($published) ?>"><?= htmlspecialchars($published) ?></time>
<strong><?= htmlspecialchars($headline) ?></strong></summary>
<div><p><?= nl2br(htmlspecialchars($story)) ?></p><?php if ($link !== ''): ?><a href="<?= htmlspecialchars($link) ?>"><?= htmlspecialchars($linkLabel) ?> &rarr;</a><?php endif; ?></div>
</details>
<?php endforeach; ?>
<?php if ($entries === null): ?><p>News is temporarily unavailable.</p><?php elseif (!$entries): ?><p>No announcements have been published yet.</p><?php endif; ?>
</section><?php endforeach; ?></div>
<section><h2>What’s different here?</h2>
<dl class="realm"><?php foreach (array_replace($serverDetails ?? [], ['Item drops' => $dropRate ?? '']) as $label => $value): ?>
<?php if ($label !== 'Chronicle' && trim($value) !== ''): ?><div><dt><?= htmlspecialchars($label) ?></dt><dd><?= htmlspecialchars($value) ?></dd></div><?php endif; ?>
<?php endforeach; ?></dl><a class="realm-info" href="index.php?view=rules">Full server information &rarr;</a>
</section></div></div>
</main><?php endif; ?>
<?php require 'includes/town-footer.php'; ?>
