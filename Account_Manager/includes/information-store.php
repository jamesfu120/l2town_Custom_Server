<?php
function informationPages(string $content, array $serverDetails): array
{
	$data = json_decode($content, true, 512, JSON_THROW_ON_ERROR);
	if (isset($data['rules'], $data['siege']))
	{
		return $data;
	}

	// Keep existing section anchors when upgrading a guide saved by the previous editor.
	$rules = ['home' => ['link', 'Season overview', 'index.php']];
	if ($data['seasonLabel'] !== '')
	{
		$rules['season-label'] = ['label', $data['seasonLabel'], ''];
	}
	$siege = $rules;
	$rules['title'] = ['title', $data['title'], ''];
	$rules['server-rules'] = ['link', 'Read the server rules', 'server-rules.php'];
	foreach ($serverDetails as $name => $value)
	{
		$rules['fact-' . substr(hash('sha256', $name), 0, 12)] = ['fact', $name, '{{' . $name . '}}'];
	}

	foreach ($data['topics'] as $slug => [$heading, $body])
	{
		$rules[$slug] = ['section', $heading, $body];
		if ($slug === 'progression')
		{
			$rules['item-drop-rate'] = ['fact', 'Item drop rate', '{{Item drops}}'];
		}
	}

	$rules['competition'] = ['section', $data['progressTitle'], ''];
	foreach ($data['milestones'] as $index => [$title, $description])
	{
		$rules['milestone-' . $index] = ['milestone', $title, $description];
	}

	$rules['siege-link'] = ['link', $data['siegeTitle'], 'index.php?view=siege'];
	$rules['downloads'] = ['link', 'Get the client and patch', 'download.php'];
	$siege['title'] = ['title', $data['siegeTitle'], ''];
	foreach ($data['siegeRules'] as $index => $point)
	{
		$siege['point-' . $index] = ['paragraph', $point, ''];
	}

	$siege['competition-link'] = ['link', $data['progressTitle'], 'index.php?view=rules#competition'];
	return ['rules' => $rules, 'siege' => $siege];
}
