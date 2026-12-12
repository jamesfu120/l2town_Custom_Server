<?php
require 'includes/config.php';
require 'includes/require-admin.php';
require 'includes/account-menu.php';
require 'includes/content-order.php';
require 'includes/information-store.php';
require 'includes/download-links.php';
header('Cache-Control: no-store');
$_SESSION['informationToken'] ??= bin2hex(random_bytes(32));
$file = __DIR__ . '/storage/information.json';
$content = file_get_contents($file);
$pages = informationPages($content, $serverDetails);
$revision = hash('sha256', $content);
$section = ($_GET['section'] ?? '') === 'siege' ? 'siege' : 'rules';
$editor = 'manage-information.php?section=' . $section;
$items = $pages[$section];
$id = $_POST['id'] ?? $_GET['edit'] ?? '';
if (!is_string($id) || ($id !== '' && !isset($items[$id])))
{
	http_response_code(404);
	exit('Item no longer exists.');
}

$types = ['section' => 'Section', 'title' => 'Page title', 'label' => 'Label', 'paragraph' => 'Paragraph', 'fact' => 'Server fact', 'milestone' => 'Milestone', 'link' => 'Link'];
[$type, $heading, $detail] = $items[$id] ?? ['section', '', ''];
$error = '';
if ($_SERVER['REQUEST_METHOD'] === 'POST')
{
	if (!is_string($_POST['token'] ?? null) || !hash_equals($_SESSION['informationToken'], $_POST['token']))
	{
		http_response_code(403);
		exit('Form expired. Reload the information editor.');
	}

	$lock = null;
	$temp = null;
	try
	{
		if (!is_string($_POST['revision'] ?? null) || !hash_equals($revision, $_POST['revision']))
		{
			throw new DomainException('Another admin updated the information. Reload the editor before saving.');
		}

		$action = $_POST['action'] ?? '';
		if ($action === 'save')
		{
			$type = is_string($_POST['type'] ?? null) ? $_POST['type'] : '';
			$heading = is_string($_POST['heading'] ?? null) ? trim($_POST['heading']) : '';
			$detail = is_string($_POST['detail'] ?? null) ? trim($_POST['detail']) : '';
			if (!isset($types[$type]) || $heading === '' || mb_strlen($heading) > 12000 || mb_strlen($detail) > 12000)
			{
				throw new InvalidArgumentException('Select an item type and enter text of up to 12,000 characters per field.');
			}

			if ($type === 'link' && !validDownloadUrl($detail))
			{
				throw new InvalidArgumentException('Enter a site path or HTTP or HTTPS link.');
			}

			if (in_array($type, ['fact', 'milestone'], true) && $detail === '')
			{
				throw new InvalidArgumentException('Enter a value or description.');
			}

			$key = $id === '' ? bin2hex(random_bytes(12)) : $id;
			$pages[$section][$key] = [$type, $heading, $detail];
		}
		elseif ($id !== '' && ($action === 'up' || $action === 'down'))
		{
			$pages[$section] = moveContentItem($items, $id, $action);
		}
		elseif ($id !== '' && $action === 'remove' && ($_POST['confirm'] ?? '') === 'yes')
		{
			unset($pages[$section][$id]);
		}
		else
		{
			throw new InvalidArgumentException('Confirm removal before deleting an item.');
		}

		$lock = fopen($file . '.lock', 'c');
		if (!$lock || !flock($lock, LOCK_EX))
		{
			throw new RuntimeException('Cannot lock guide storage.');
		}
		if (!hash_equals($revision, hash_file('sha256', $file)))
		{
			throw new DomainException('Another admin updated the information. Reload the editor before saving.');
		}

		$content = json_encode($pages, JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE | JSON_THROW_ON_ERROR) . "\n";
		$temp = tempnam(dirname($file), 'guide-');
		if (!$temp || file_put_contents($temp, $content) !== strlen($content) || !rename($temp, $file))
		{
			throw new RuntimeException('Cannot save guide storage.');
		}
		$temp = null;
	}
	catch (DomainException $exception)
	{
		http_response_code(409);
		$revision = '';
		$error = $exception->getMessage();
	}
	catch (InvalidArgumentException $exception)
	{
		http_response_code(422);
		$error = $exception->getMessage();
	}
	catch (Throwable $exception)
	{
		error_log('Information editor: ' . $exception->getMessage());
		$error = 'Unable to save the guide. Try again.';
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
		$_SESSION['informationSaved'] = true;
		header('Location: ' . $editor, true, 303);
		exit;
	}
}

$page = 'information';
require 'includes/town-header.php';
?>
<main class="interior realm-guide"><div class="account-layout">
<?php accountMenu('information', true); ?>
<section class="panel account-panel news-editor"><h1>Manage information</h1>
<?php if ($error !== ''): ?><p role="alert"><?= htmlspecialchars($error) ?></p><?php elseif (!empty($_SESSION['informationSaved'])): ?><p role="status">Information updated.</p><?php endif; unset($_SESSION['informationSaved']); ?>
<nav class="editor-sections" aria-label="Information pages"><a class="textlink" href="manage-information.php?section=rules" <?= $section === 'rules' ? 'aria-current="page"' : '' ?>>Information</a><a class="textlink" href="manage-information.php?section=siege" <?= $section === 'siege' ? 'aria-current="page"' : '' ?>>Siege briefing</a></nav>
<?php if ($id !== '' || isset($_GET['add']) || ($error !== '' && ($_POST['action'] ?? '') === 'save')): ?>
<h2><?= $id === '' ? 'Add item' : 'Edit item' ?></h2>
<form method="post"><input type="hidden" name="id" value="<?= htmlspecialchars($id) ?>"><input type="hidden" name="token" value="<?= $_SESSION['informationToken'] ?>"><input type="hidden" name="revision" value="<?= htmlspecialchars($revision) ?>">
<label>Item type<select name="type" id="item-type"><?php foreach ($types as $key => $name): ?><option value="<?= $key ?>" <?= $key === $type ? 'selected' : '' ?>><?= $name ?></option><?php endforeach; ?></select></label>
<label>Heading or text<textarea name="heading" rows="2" maxlength="12000" required><?= htmlspecialchars($heading) ?></textarea></label>
<label id="item-detail"><span>Content, value or link URL</span><textarea name="detail" rows="4" maxlength="12000"><?= htmlspecialchars($detail) ?></textarea></label>
<script>
const itemType = document.getElementById('item-type');
const itemDetail = document.getElementById('item-detail');
function updateDetailField()
{
	const labels = {section:'Body (optional)', fact:'Value', milestone:'Description', link:'Link URL'};
	itemDetail.style.display = labels[itemType.value] ? '' : 'none';
	itemDetail.querySelector('span').textContent = labels[itemType.value] || '';
}
itemType.addEventListener('change', updateDetailField);
updateDetailField();
</script>
<button class="button primary" name="action" value="save"><?= $id === '' ? 'Publish item' : 'Save changes' ?></button>
<p><a class="textlink" href="<?= $editor ?>">Back to items</a></p>
<?php if ($id !== ''): ?><label><span><input type="checkbox" style="width:auto" name="confirm" value="yes"> Confirm removal</span></label><button class="button secondary" formnovalidate name="action" value="remove">Remove item</button><?php endif; ?>
</form>
<?php else: ?>
<p><a class="button primary" href="<?= $editor ?>&amp;add=1">Add item</a></p>
<?php if (!$items): ?><p>No items published.</p><?php else: ?><ol class="information-items">
<?php foreach ($items as $key => [$kind, $text, $value]): ?><li><small><?= htmlspecialchars($types[$kind]) ?></small><a class="textlink" href="<?= $editor ?>&amp;edit=<?= rawurlencode((string) $key) ?>"><?= htmlspecialchars($text) ?></a><?php orderButtons((string) $key, $items, $_SESSION['informationToken'], $revision); ?></li><?php endforeach; ?>
</ol><?php endif; ?>
<?php endif; ?>
<p><a class="textlink" href="index.php?view=<?= $section ?>">View public page</a></p>
</section></div></main>
<?php require 'includes/town-footer.php'; ?>
