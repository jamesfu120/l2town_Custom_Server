<?php
function readServerRules(string $file): array
{
	clearstatcache(true, $file);
	$rules = json_decode(file_get_contents($file), true, 512, JSON_THROW_ON_ERROR);
	if (!is_array($rules))
	{
		throw new RuntimeException('Invalid rules file.');
	}

	foreach ($rules as $rule)
	{
		if (!is_array($rule) || !is_string($rule[0] ?? null) || !is_string($rule[1] ?? null))
		{
			throw new RuntimeException('Invalid rule.');
		}
	}
	return $rules;
}
