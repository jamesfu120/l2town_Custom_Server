<?php
function validDownloadUrl(string $url): bool
{
	if (strlen($url) > 2048 || str_contains($url, chr(92)) || preg_match('/[[:space:][:cntrl:]]/', $url))
	{
		return false;
	}

	if (preg_match('~^https?://~i', $url))
	{
		return filter_var($url, FILTER_VALIDATE_URL) !== false;
	}
	return preg_match('~^(?:/(?!/)|[a-z0-9._-])~i', $url) && parse_url($url, PHP_URL_SCHEME) === null;
}

function readDownloadLinks(string $file): array
{
	clearstatcache(true, $file);
	$entries = [];
	$content = file_get_contents($file);
	if ($content === false)
	{
		throw new RuntimeException('Cannot read downloads.');
	}

	$rows = json_decode($content, true, 512, JSON_THROW_ON_ERROR);
	if (!is_array($rows))
	{
		throw new RuntimeException('Invalid download list.');
	}

	foreach ($rows as $row)
	{
		$id = $row['id'] ?? null;
		$label = $row['label'] ?? null;
		$url = $row['url'] ?? null;
		if (!is_string($id) || !is_string($label) || !is_string($url))
		{
			throw new RuntimeException('Invalid download row.');
		}

		if (!preg_match('/^[a-z0-9-]+$/D', $id) || isset($entries[$id]) || $label === '' || ($url !== '' && !validDownloadUrl($url)))
		{
			throw new RuntimeException('Invalid download entry.');
		}

		$entries[$id] = [$label, $url];
	}
	return $entries;
}
