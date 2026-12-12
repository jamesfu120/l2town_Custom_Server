<?php
if (empty($_SESSION['account']))
{
	header('Location: index.php?view=login');
	exit;
}

$conn = new mysqli($server_host, $db_user_name, $db_user_password, $db_database);
$query = $conn->prepare('SELECT password, accessLevel FROM accounts WHERE login = ?');
$query->bind_param('s', $_SESSION['account']);
$query->execute();
$account = $query->get_result()->fetch_assoc();
$conn->close();

if (!$account || (int) $account['accessLevel'] !== ($dashboardEditAccessLevel ?? $newsAdminLevel ?? 100) || !hash_equals($account['password'], $_SESSION['password'] ?? ''))
{
	http_response_code(403);
	exit('Administrator access required.');
}
