<?php
require 'includes/config.php';
require 'includes/news-store.php';

require 'includes/require-admin.php';
require_once 'includes/content-order.php';

$_SESSION['newsToken'] ??= bin2hex(random_bytes(32));
$isPost = $_SERVER['REQUEST_METHOD'] === 'POST';
$id = $isPost ? ($_POST['id'] ?? '') : ($_GET['edit'] ?? '');
if (!is_string($id))
{
	http_response_code(400);
	exit('Invalid announcement.');
}

$records = ($_GET['section'] ?? '') === 'records';
$editorUrl = $records ? 'manage-news.php?section=records' : 'manage-news.php';
$store = __DIR__ . ($records ? '/storage/realm-records.json' : '/storage/news.json');
$posts = readNews($store);
$revision = hash('sha256', serialize($posts));
if ($id !== '' && !isset($posts[$id]))
{
	http_response_code(404);
	exit('Announcement not found.');
}

[$date, $title, $body, $label, $url] = $posts[$id] ?? [date('Y-m-d'), '', '', '', ''];
$error = '';
if ($isPost)
{
	if (!is_string($_POST['token'] ?? null) || !hash_equals($_SESSION['newsToken'], $_POST['token']))
	{
		http_response_code(403);
		exit('Form expired. Reload the news editor.');
	}

	$action = $_POST['action'] ?? '';
	$post = null;
	if ($action === 'save')
	{
		$fields = [];
		foreach (['date', 'title', 'body', 'label', 'url'] as $field)
		{
			$fields[] = is_string($_POST[$field] ?? null) ? trim($_POST[$field]) : '';
		}
		[$date, $title, $body, $label, $url] = $fields;
		$day = DateTimeImmutable::createFromFormat('!Y-m-d', $date);
		if (!$day || $day->format('Y-m-d') !== $date || $title === '' || $body === '')
		{
			$error = 'Enter a valid date, headline and announcement.';
		}
		elseif (mb_strlen($title) > 160 || mb_strlen($body) > 12000 || mb_strlen($label) > 120 || strlen($url) > 2000)
		{
			$error = 'Shorten the announcement or its link.';
		}
		elseif (($label === '') !== ($url === ''))
		{
			$error = 'Enter both the link text and its destination, or leave both empty.';
		}
		elseif ($url !== '')
		{
			$scheme = parse_url($url, PHP_URL_SCHEME);
			$local = $scheme === null && preg_match('~^(?:/(?!/)|[a-z0-9._-])~i', $url);
			$external = in_array(strtolower((string) $scheme), ['https', 'http'], true) && filter_var($url, FILTER_VALIDATE_URL);
			if ((!$local && !$external) || str_contains($url, chr(92)) || preg_match('/[[:cntrl:][:space:]]/', $url))
			{
				$error = 'Use a website path or an HTTP or HTTPS address.';
			}
		}

		$post = $fields;
	}
	elseif (!in_array($action, ['up', 'down'], true) && ($action !== 'delete' || $id === '' || ($_POST['confirmDelete'] ?? '') !== 'yes'))
	{
		$error = 'Confirm the deletion before removing this announcement.';
	}

	if ($error === '')
	{
		try
		{
			saveNews($store, (string) ($_POST['revision'] ?? ''), $id, $post, $action);
			$_SESSION['newsMessage'] = 'Changes saved.';
			header('Location: ' . $editorUrl, true, 303);
			exit;
		}
		catch (DomainException $e)
		{
			http_response_code(409);
			$error = $e->getMessage();
		}
		catch (Throwable $e)
		{
			error_log('News save failed: ' . $e->getMessage());
			$error = 'Unable to save the announcement. Try again later.';
		}
	}
	// Keep the revision the editor actually saw until they reload.
	$revision = is_string($_POST['revision'] ?? null) ? $_POST['revision'] : '';
}

$message = $_SESSION['newsMessage'] ?? '';
unset($_SESSION['newsMessage']);
require 'includes/account-menu.php';
$page = 'news';
require 'includes/town-header.php';
?>
<main class="interior realm-guide"><div class="account-layout">
<?php accountMenu('news', true); ?>
<section class="panel account-panel news-editor">
<h1><?= $records ? 'Manage realm records' : 'Manage news' ?></h1>
<nav class="editor-sections" aria-label="Publication type"><a class="textlink" href="manage-news.php" <?= !$records ? 'aria-current="page"' : '' ?>>Server news</a><a class="textlink" href="manage-news.php?section=records" <?= $records ? 'aria-current="page"' : '' ?>>Realm records</a></nav>
<?php if ($message !== ''): ?><p role="status"><?= htmlspecialchars($message) ?></p><?php endif; ?>
<?php if ($error !== ''): ?><p role="alert"><?= htmlspecialchars($error) ?></p><?php endif; ?>
<h2><?= $id === '' ? 'New' : 'Edit' ?> <?= $records ? 'realm record' : 'announcement' ?></h2>
<form method="post">
<input type="hidden" name="token" value="<?= $_SESSION['newsToken'] ?>">
<input type="hidden" name="revision" value="<?= htmlspecialchars($revision) ?>">
<input type="hidden" name="id" value="<?= htmlspecialchars($id) ?>">
<label>Publication date<input type="date" name="date" required value="<?= htmlspecialchars($date) ?>"></label>
<label>Headline<input name="title" required maxlength="160" value="<?= htmlspecialchars($title) ?>"></label>
<label><?= $records ? 'Result' : 'Announcement' ?><textarea rows="6" name="body" required maxlength="12000"><?= htmlspecialchars($body) ?></textarea></label>
<label>Link text (optional)<input name="label" maxlength="120" value="<?= htmlspecialchars($label) ?>"></label>
<label>Link destination (optional)<input name="url" maxlength="2000" value="<?= htmlspecialchars($url) ?>"></label>
<button class="button primary" name="action" value="save"><?= $id === '' ? 'Publish' : 'Save changes' ?></button>
<?php if ($id !== ''): ?>
<p><a class="textlink" href="<?= $editorUrl ?>">Cancel editing</a></p>
<hr><label><span><input type="checkbox" style="width:auto" name="confirmDelete" value="yes"> Confirm deletion of this announcement</span></label>
<button class="button secondary" name="action" value="delete" formnovalidate>Delete announcement</button>
<?php endif; ?></form>
<h2>Published <?= $records ? 'realm records' : 'announcements' ?></h2>
<?php if (!$posts): ?><p>Nothing published yet.</p><?php else: ?><ul>
<?php foreach ($posts as $key => $entry): ?><li><a class="textlink" href="<?= $records ? 'manage-news.php?section=records&amp;edit=' : 'manage-news.php?edit=' ?><?= rawurlencode((string) $key) ?>"><?= htmlspecialchars($entry[1]) ?></a> <small><?= htmlspecialchars($entry[0]) ?></small><?php orderButtons((string) $key, $posts, $_SESSION['newsToken'], $revision); ?></li><?php endforeach; ?>
</ul><?php endif; ?><a class="textlink" href="index.php#<?= $records ? 'records' : 'news' ?>">View on homepage &rarr;</a>
</section></div></main>
<?php require 'includes/town-footer.php'; ?>
