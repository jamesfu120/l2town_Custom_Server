<?php
function readNews(string $file): array
{
	clearstatcache(true, $file);
	$json = file_get_contents($file);
	if ($json === false)
	{
		throw new RuntimeException('Cannot read announcements.');
	}

	$posts = json_decode($json, true, 512, JSON_THROW_ON_ERROR);
	if (!is_array($posts))
	{
		throw new RuntimeException('Invalid news file.');
	}

	foreach ($posts as $post)
	{
		if (!is_array($post) || array_keys($post) !== [0, 1, 2, 3, 4])
		{
			throw new RuntimeException('Invalid announcement.');
		}
		foreach ($post as $value)
		{
			if (!is_string($value))
			{
				throw new RuntimeException('Invalid announcement field.');
			}
		}
	}
	return $posts;
}

function saveNews(string $file, string $revision, string $id, ?array $post, string $action = 'save'): void
{
	$directory = dirname($file);
	if (!is_dir($directory) && !mkdir($directory, 0700, true) && !is_dir($directory))
	{
		throw new RuntimeException('Cannot create news directory.');
	}

	// A separate lock keeps concurrent editors coordinated when the data file is replaced.
	$lock = fopen($file . '.lock', 'c');
	if (!$lock)
	{
		throw new RuntimeException('Cannot open news lock.');
	}

	$temp = null;
	try
	{
		if (!flock($lock, LOCK_EX))
		{
			throw new RuntimeException('Cannot lock announcements.');
		}

		$posts = readNews($file);
		if (!hash_equals(hash('sha256', serialize($posts)), $revision))
		{
			throw new DomainException('Another editor changed the news. Reload the editor before saving.');
		}
		if ($id !== '' && !isset($posts[$id]))
		{
			throw new DomainException('This announcement no longer exists.');
		}

		if ($action === 'up' || $action === 'down')
		{
			$posts = moveContentItem($posts, $id, $action);
		}
		elseif ($post === null)
		{
			unset($posts[$id]);
		}
		elseif ($id === '')
		{
			$posts = [bin2hex(random_bytes(12)) => $post] + $posts;
		}
		else
		{
			$posts[$id] = $post;
		}

		$json = json_encode($posts, JSON_THROW_ON_ERROR | JSON_PRETTY_PRINT | JSON_UNESCAPED_UNICODE);
		$temp = tempnam($directory, 'news-');
		if ($temp === false || file_put_contents($temp, $json) !== strlen($json) || !rename($temp, $file))
		{
			throw new RuntimeException('Cannot save announcements.');
		}
		$temp = null;
	}
	finally
	{
		if (is_string($temp) && is_file($temp))
		{
			unlink($temp);
		}
		fclose($lock);
	}
}
