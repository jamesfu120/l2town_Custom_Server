<?php
function moveContentItem(array $items, string $id, string $action): array
{
	$keys = array_keys($items);
	$index = array_search($id, array_map('strval', $keys), true);
	if ($index === false || !in_array($action, ['up', 'down'], true))
	{
		throw new DomainException('Reload the list before moving an item.');
	}

	$next = $index + ($action === 'up' ? -1 : 1);
	if (!isset($keys[$next]))
	{
		return $items;
	}

	[$keys[$index], $keys[$next]] = [$keys[$next], $keys[$index]];
	$ordered = [];
	foreach ($keys as $key)
	{
		$ordered[$key] = $items[$key];
	}
	return $ordered;
}

function orderButtons(string $id, array $items, string $token, string $revision): void
{
?>
<form method="post" class="order-buttons">
<input type="hidden" name="id" value="<?= htmlspecialchars($id) ?>"><input type="hidden" name="token" value="<?= htmlspecialchars($token) ?>"><input type="hidden" name="revision" value="<?= htmlspecialchars($revision) ?>">
<button name="action" value="up" <?= (string) array_key_first($items) === $id ? 'disabled' : '' ?>>Move up</button>
<button name="action" value="down" <?= (string) array_key_last($items) === $id ? 'disabled' : '' ?>>Move down</button>
</form>
<?php
}
