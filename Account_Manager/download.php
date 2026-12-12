<?php
require 'includes/config.php';
require 'includes/download-links.php';
$manage = ($_GET['manage'] ?? '') === '1';
if ($manage)
{
	require 'includes/require-admin.php';
	require_once 'includes/content-order.php';
	require 'includes/account-menu.php';
	header('Cache-Control: no-store');
	$_SESSION['downloadToken'] ??= bin2hex(random_bytes(32));
}

$file = __DIR__ . '/storage/downloads.json';
$links = readDownloadLinks($file);
$revision = hash('sha256', serialize($links));
$message = '';
$id = $manage ? ($_POST['id'] ?? $_GET['edit'] ?? '') : '';
if (!is_string($id) || ($id !== '' && !isset($links[$id])))
{
	http_response_code(404);
	exit('Download no longer exists.');
}

[$label, $url] = $links[$id] ?? ['', ''];
if ($manage && $_SERVER['REQUEST_METHOD'] === 'POST')
{
	if (!is_string($_POST['token'] ?? null) || !hash_equals($_SESSION['downloadToken'], $_POST['token']))
	{
		http_response_code(403);
		exit('Form expired. Reload the download editor.');
	}

	$revision = is_string($_POST['revision'] ?? null) ? $_POST['revision'] : '';
	$action = $_POST['action'] ?? '';
	if ($action === 'save')
	{
		$label = is_string($_POST['label'] ?? null) ? trim($_POST['label']) : '';
		$url = is_string($_POST['url'] ?? null) ? trim($_POST['url']) : '';
		if ($label === '' || mb_strlen($label) > 120 || preg_match('/[[:cntrl:]]/', $label))
		{
			$message = 'Enter link text of up to 120 characters on one line.';
		}
		elseif (!isset($_POST['url']) || !is_string($_POST['url']) || ($url === '' && $id === '') || ($url !== '' && !validDownloadUrl($url)))
		{
			$message = 'Enter a site path or an HTTP or HTTPS download URL.';
		}
	}
	elseif (!in_array($action, ['up', 'down'], true) && ($action !== 'remove' || $id === '' || ($_POST['confirm'] ?? '') !== 'yes'))
	{
		$message = 'Confirm the removal before deleting a download.';
	}

	if ($message === '')
	{
		$lock = null;
		$temp = null;
		try
		{
			$directory = dirname($file);
			if (!is_dir($directory) && !mkdir($directory, 0700, true) && !is_dir($directory))
			{
				throw new RuntimeException('Cannot create settings directory.');
			}

			$lock = fopen($file . '.lock', 'c');
			if (!$lock || !flock($lock, LOCK_EX))
			{
				throw new RuntimeException('Cannot lock download settings.');
			}

			if (!hash_equals(hash('sha256', serialize(readDownloadLinks($file))), $revision))
			{
				http_response_code(409);
				$message = 'Another admin changed the downloads. Reload the editor before saving.';
			}
			else
			{
				if ($action === 'up' || $action === 'down')
				{
					$links = moveContentItem($links, $id, $action);
				}
				elseif ($action === 'remove')
				{
					unset($links[$id]);
				}
				else
				{
					$key = $id === '' ? bin2hex(random_bytes(12)) : $id;
					$links[$key] = [$label, $url];
				}

				$rows = [];
				foreach ($links as $key => [$text, $destination])
				{
					$rows[] = ['id' => (string) $key, 'label' => $text, 'url' => $destination];
				}

				$contents = json_encode($rows, JSON_THROW_ON_ERROR | JSON_PRETTY_PRINT | JSON_UNESCAPED_SLASHES | JSON_UNESCAPED_UNICODE) . "\n";
				$temp = tempnam($directory, 'downloads-');
				if (!$temp || file_put_contents($temp, $contents) !== strlen($contents) || !rename($temp, $file))
				{
					throw new RuntimeException('Cannot publish download settings.');
				}

				$temp = null;
				$_SESSION['downloadsSaved'] = true;
			}
		}
		catch (Throwable $exception)
		{
			error_log('Download settings: ' . $exception->getMessage());
			$message = 'Unable to save the links. Try again.';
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

		if ($message === '')
		{
			header('Location: download.php?manage=1', true, 303);
			exit;
		}
	}
}

$page = 'download';
require 'includes/town-header.php';
?>
<?php if ($manage): ?>
<main class="interior realm-guide"><div class="account-layout">
<?php accountMenu('downloads', true); ?>
<section class="panel account-panel"><h1>Manage downloads</h1>
<h2><?= $id === '' ? 'Add download' : 'Edit download' ?></h2>
<?php if ($message !== ''): ?><p role="alert"><?= htmlspecialchars($message) ?></p><?php elseif (!empty($_SESSION['downloadsSaved'])): ?><p role="status">Downloads saved.</p><?php endif; unset($_SESSION['downloadsSaved']); ?>
<form method="post"><input type="hidden" name="token" value="<?= $_SESSION['downloadToken'] ?>"><input type="hidden" name="revision" value="<?= htmlspecialchars($revision) ?>"><input type="hidden" name="id" value="<?= htmlspecialchars($id) ?>">
<label>Link text<input name="label" value="<?= htmlspecialchars($label) ?>" maxlength="120" required></label>
<label>Download URL<input name="url" value="<?= htmlspecialchars($url) ?>" maxlength="2048" spellcheck="false" <?= $id === '' ? 'required' : '' ?>></label>
<button class="button primary" name="action" value="save"><?= $id === '' ? 'Add download' : 'Save changes' ?></button>
<?php if ($id !== ''): ?><p>Clear the URL to unpublish this download.</p><p><a class="textlink" href="download.php?manage=1">Cancel editing</a></p>
<label><span><input type="checkbox" style="width:auto" name="confirm" value="yes"> Confirm removal</span></label>
<button class="button secondary" name="action" value="remove" formnovalidate>Remove download</button><?php endif; ?></form>
<h2>Download list</h2>
<?php if (!$links): ?><p>No downloads added yet.</p><?php else: ?><ul>
<?php foreach ($links as $key => [$text, $destination]): ?><li><a class="textlink" href="download.php?manage=1&amp;edit=<?= rawurlencode((string) $key) ?>"><?= htmlspecialchars($text) ?></a><?= $destination === '' ? ' (unpublished)' : '' ?><?php orderButtons((string) $key, $links, $_SESSION['downloadToken'], $revision); ?></li><?php endforeach; ?></ul><?php endif; ?>
<p><a class="textlink" href="download.php">View public downloads</a></p>
</section></div></main>
<?php else: ?>
<main class="interior downloads"><section class="panel">
<p class="kicker">GAME FILES</p><h1>Downloads</h1>
<?php $published = false; foreach ($links as [$text, $destination]): ?>
<?php if ($destination !== ''): $published = true; ?>
<div class="file"><a class="button primary" href="<?= htmlspecialchars($destination) ?>" target="_blank" rel="noopener"><?= icon('download') ?> <?= htmlspecialchars($text) ?></a></div>
<?php endif; endforeach; ?>
<?php if (!$published): ?><p>No file has been published yet.</p><?php endif; ?>
<?php if (empty($_SESSION['account'])): ?><a class="textlink" href="index.php?view=register">Create an account</a><?php else: ?><a class="textlink" href="dashboard.php">Account dashboard</a><?php endif; ?>
</section></main>
<?php endif; require 'includes/town-footer.php'; ?>
