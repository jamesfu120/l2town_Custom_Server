<?php
// Start session before any output.
if (session_status() === PHP_SESSION_NONE)
{
	session_start();
}

	$server_host 		= '127.0.0.1';
	$db_user_name 		= 'root';
	$db_user_password	= '';
	$db_database		= 'l2jmobius';
	
	//Link for Site - http:// or https:// on front
	$siteURL = 'http://127.0.0.1';
	
	// Replace the placeholder with your community invite.
	$discordInvite = 'https://discord.gg/YOUR_INVITE_CODE';

	// Server title settings appear in homepage display order.
	$seasonLabel = 'Seasonal realm';
	$brandName = 'Mobius Realm';
	$chronicle = 'Chronicle';

	$brandSubtitle = '';
	$brandCrest = 'favicons/castle-shield.svg';
	$siteFavicon = 'favicons/castle-shield.svg';
	$openingLabel = 'Opens 16 January · 19:00 UTC';
	// Only accounts with this exact access level can edit news, realm records, downloads, guide information and rules.
	$dashboardEditAccessLevel = 100;

	// Empty values are hidden from the realm facts.
	$serverDetails = ['Chronicle' => $chronicle, 'Experience' => 'x3', 'Client limit' => '1 per player', 'Shop' => 'Cosmetics only'];
	$dropRate = 'x1';
	
	//Server Reply Email Address
	$CONFIG['emailaddress'] = '';
	// Auto tries host mail first, then direct delivery. Use 'host' or 'direct' to select only one.
	$mailTransport = 'auto';

// Log errors to file instead of suppressing them entirely.
error_reporting(E_ALL);
ini_set('display_errors', 0);
ini_set('log_errors', 1);
ini_set('error_log', __DIR__ . '/../error.log');

// Global exception handler to prevent blank screens.
set_exception_handler(
	function($e)
	{
		error_log('Uncaught Exception: ' . $e->getMessage() . ' in ' . $e->getFile() . ':' . $e->getLine());
		
		if (!headers_sent())
		{
			header('HTTP/1.1 500 Internal Server Error');
		}
		
		echo '<!DOCTYPE html><html><head><title>Error</title></head><body>';
		echo '<h3>Something went wrong. Please try again later.</h3>';
		echo '</body></html>';
		exit();
	}
);
?>
