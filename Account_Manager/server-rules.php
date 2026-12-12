<?php
require 'includes/config.php';
require 'includes/server-rules-store.php';
$manage = ($_GET['manage'] ?? '') === '1';
if ($manage)
{
	require 'includes/require-admin.php';
	require_once 'includes/content-order.php';
	require 'includes/account-menu.php';
	header('Cache-Control: no-store');
	$_SESSION['rulesToken'] ??= bin2hex(random_bytes(32));
}

$file = __DIR__ . '/storage/rules.json';
$rules = readServerRules($file);
$revision = hash('sha256', serialize($rules));
$id = $manage ? ($_POST['id'] ?? $_GET['edit'] ?? '') : '';
if (!is_string($id) || ($id !== '' && !isset($rules[$id])))
{
	http_response_code(404);
	exit('Rule no longer exists.');
}

[$title, $body] = $rules[$id] ?? ['', ''];
$error = '';
if ($manage && $_SERVER['REQUEST_METHOD'] === 'POST')
{
	if (!is_string($_POST['token'] ?? null) || !hash_equals($_SESSION['rulesToken'], $_POST['token']))
	{
		http_response_code(403);
		exit('Form expired. Reload the rules editor.');
	}

	$revision = is_string($_POST['revision'] ?? null) ? $_POST['revision'] : '';
	$action = $_POST['action'] ?? '';
	if ($action === 'save')
	{
		$title = is_string($_POST['title'] ?? null) ? trim($_POST['title']) : '';
		$body = is_string($_POST['body'] ?? null) ? trim($_POST['body']) : '';
		if ($title === '' || $body === '' || mb_strlen($title) > 160 || mb_strlen($body) > 12000)
		{
			$error = 'Enter a heading of up to 160 characters and rule text of up to 12,000 characters.';
		}
	}
	elseif (!in_array($action, ['up', 'down'], true) && ($action !== 'remove' || $id === '' || ($_POST['confirm'] ?? '') !== 'yes'))
	{
		$error = 'Confirm removal before deleting a rule.';
	}

	if ($error === '')
	{
		$lock = null;
		$temp = null;
		try
		{
			$directory = dirname($file);
			if (!is_dir($directory) && !mkdir($directory, 0700, true) && !is_dir($directory))
			{
				throw new RuntimeException('Cannot create rules directory.');
			}

			$lock = fopen($file . '.lock', 'c');
			if (!$lock || !flock($lock, LOCK_EX))
			{
				throw new RuntimeException('Cannot lock rules.');
			}

			$current = readServerRules($file);
			if (!hash_equals(hash('sha256', serialize($current)), $revision) || ($id !== '' && !isset($current[$id])))
			{
				http_response_code(409);
				$error = 'Another admin changed the rules. Reload the editor before saving.';
			}
			else
			{
				if ($action === 'up' || $action === 'down')
				{
					$current = moveContentItem($current, $id, $action);
				}
				elseif ($action === 'remove')
				{
					unset($current[$id]);
				}
				else
				{
					$key = $id === '' ? bin2hex(random_bytes(16)) : $id;
					$current[$key] = [$title, $body];
				}

				$content = json_encode($current, JSON_THROW_ON_ERROR | JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);
				$temp = tempnam($directory, 'rules-');
				if (!$temp || file_put_contents($temp, $content) !== strlen($content) || !rename($temp, $file))
				{
					throw new RuntimeException('Cannot publish rules.');
				}

				$temp = null;
			}
		}
		catch (Throwable $exception)
		{
			error_log('Rule editor: ' . $exception->getMessage());
			$error = 'Unable to save the rules. Try again.';
		}
		finally
		{
			if ($temp && is_file($temp))
			{
				unlink($temp);
			}

			if (is_resource($lock))
			{
				fclose($lock);
			}
		}

		if ($error === '')
		{
			$_SESSION['rulesSaved'] = true;
			header('Location: server-rules.php?manage=1', true, 303);
			exit;
		}
	}
}

$page = 'rules';
require 'includes/town-header.php';
?>
<?php if ($manage): ?>
<main class="interior realm-guide"><div class="account-layout">
<?php accountMenu('rules', true); ?>
<section class="panel account-panel news-editor"><h1>Manage rules</h1>
<h2><?= $id === '' ? 'Add rule' : 'Edit rule' ?></h2>
<?php if ($error !== ''): ?><p role="alert"><?= htmlspecialchars($error) ?></p><?php elseif (!empty($_SESSION['rulesSaved'])): ?><p role="status">Rules updated.</p><?php endif; unset($_SESSION['rulesSaved']); ?>
<form method="post"><input type="hidden" name="id" value="<?= htmlspecialchars($id) ?>"><input type="hidden" name="token" value="<?= $_SESSION['rulesToken'] ?>"><input type="hidden" name="revision" value="<?= htmlspecialchars($revision) ?>">
<label>Heading<input name="title" maxlength="160" required value="<?= htmlspecialchars($title) ?>"></label>
<label>Rule text<textarea name="body" rows="5" maxlength="12000" required><?= htmlspecialchars($body) ?></textarea></label>
<button class="button primary" name="action" value="save"><?= $id === '' ? 'Publish rule' : 'Save changes' ?></button>
<?php if ($id !== ''): ?><p><a class="textlink" href="server-rules.php?manage=1">Cancel editing</a></p>
<label><span><input type="checkbox" name="confirm" value="yes" style="width:auto"> Confirm removal</span></label>
<button class="button secondary" name="action" value="remove" formnovalidate>Remove rule</button><?php endif; ?></form>
<h2>Published rules</h2>
<?php if (!$rules): ?><p>No rules have been published yet.</p><?php else: ?><ul>
<?php foreach ($rules as $key => [$heading, $text]): ?><li><a class="textlink" href="server-rules.php?manage=1&amp;edit=<?= rawurlencode((string) $key) ?>"><?= htmlspecialchars($heading) ?></a><?php orderButtons((string) $key, $rules, $_SESSION['rulesToken'], $revision); ?></li><?php endforeach; ?></ul><?php endif; ?>
<p><a class="textlink" href="server-rules.php">View public rules</a></p>
</section></div></main>
<?php else: ?>
<main class="interior realm-guide"><section class="panel">
<h1>Server rules</h1>
<?php if (!$rules): ?><p>No rules have been published yet.</p><?php endif; ?>
<?php foreach ($rules as [$heading, $text]): ?>
<section class="guide-topic"><h2><?= htmlspecialchars($heading) ?></h2><p><?= nl2br(htmlspecialchars($text)) ?></p></section>
<?php endforeach; ?>
</section></main>
<?php endif; require 'includes/town-footer.php'; ?>
