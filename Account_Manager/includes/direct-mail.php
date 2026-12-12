<?php
namespace RealmMail;

function smtpReply($socket, int $expected, float $deadline): bool
{
	for ($lines = 0; $lines < 64; $lines++)
	{
		$remaining = $deadline - microtime(true);
		if ($remaining <= 0)
		{
			return false;
		}

		stream_set_timeout($socket, (int) $remaining, (int) (($remaining - (int) $remaining) * 1000000));
		$line = fgets($socket, 514);
		if ($line === false || !str_ends_with($line, "\r\n") || substr($line, 0, 3) !== (string) $expected)
		{
			return false;
		}

		if ($line[3] === ' ' || $line[3] === "\r")
		{
			return true;
		}

		if ($line[3] !== '-')
		{
			return false;
		}
	}
	return false;
}

function smtpWrite($socket, string $data, float $deadline): bool
{
	$length = strlen($data);
	for ($offset = 0; $offset < $length; $offset += $written)
	{
		if (microtime(true) >= $deadline)
		{
			return false;
		}

		$written = @fwrite($socket, substr($data, $offset));
		if (!$written)
		{
			return false;
		}
	}
	return true;
}

function publicMailIp(string $ip): bool
{
	if (!filter_var($ip, FILTER_VALIDATE_IP, FILTER_FLAG_NO_PRIV_RANGE | FILTER_FLAG_NO_RES_RANGE))
	{
		return false;
	}

	// Older PHP versions omit several special-use networks from their address filters.
	if (str_contains($ip, ':'))
	{
		$packed = inet_pton($ip);
		return (ord($packed[0]) & 0xe0) === 0x20 && substr($packed, 0, 2) !== "\x20\x02" && !(substr($packed, 0, 2) === "\x20\x01" && ord($packed[2]) < 2) && !str_starts_with($packed, "\x3f\xff");
	}

	return !preg_match('/^(?:0\.|100\.(?:6[4-9]|[7-9][0-9]|1[01][0-9]|12[0-7])\.|192\.(?:0\.0|0\.2|88\.99)\.|198\.(?:18|19|51\.100)\.|203\.0\.113\.|(?:22[4-9]|23[0-9]|24[0-9]|25[0-5])\.)/', $ip);
}

function sendResetEmail(string $sender, string $recipient, string $link): bool
{
	if (!filter_var($sender, FILTER_VALIDATE_EMAIL) || !filter_var($recipient, FILTER_VALIDATE_EMAIL) || preg_match('/[\r\n<>]/', $sender . $recipient))
	{
		return false;
	}

	$domain = substr(strrchr($recipient, '@'), 1);
	$identity = substr(strrchr($sender, '@'), 1);
	if (!filter_var($domain, FILTER_VALIDATE_DOMAIN, FILTER_FLAG_HOSTNAME) || !filter_var($identity, FILTER_VALIDATE_DOMAIN, FILTER_FLAG_HOSTNAME))
	{
		return false;
	}

	$deadline = microtime(true) + 15;
	$servers = @dns_get_record($domain . '.', DNS_MX);
	if ($servers === false)
	{
		return false;
	}

	if (!$servers)
	{
		$servers[] = ['target' => $domain, 'pri' => 0];
	}

	array_multisort(array_column($servers, 'pri'), SORT_ASC, SORT_NUMERIC, $servers);
	$body = "Choose a new password within 30 minutes:\r\n\r\n" . $link . "\r\n\r\nIf you did not request this, you can ignore this email.";
	$message = "From: <$sender>\r\nTo: <$recipient>\r\nDate: " . date(DATE_RFC2822) . "\r\nMessage-ID: <" . bin2hex(random_bytes(16)) . "@$identity>\r\nSubject: Reset your account password\r\nMIME-Version: 1.0\r\nContent-Type: text/plain; charset=UTF-8\r\nContent-Transfer-Encoding: base64\r\n\r\n" . chunk_split(base64_encode($body)) . ".\r\n";
	foreach (array_slice($servers, 0, 4) as $server)
	{
		$peer = rtrim($server['target'], '.');
		if ($peer === '' || microtime(true) >= $deadline)
		{
			return false;
		}

		if (!filter_var($peer, FILTER_VALIDATE_DOMAIN, FILTER_FLAG_HOSTNAME))
		{
			continue;
		}

		$addresses = @dns_get_record($peer . '.', DNS_A | DNS_AAAA);
		foreach (array_slice($addresses ?: [], 0, 8) as $address)
		{
			$ip = $address['ip'] ?? $address['ipv6'] ?? '';
			if (!publicMailIp($ip))
			{
				continue;
			}

			$remaining = $deadline - microtime(true);
			if ($remaining <= 0)
			{
				return false;
			}

			$endpoint = str_contains($ip, ':') ? "[$ip]" : $ip;
			$context = stream_context_create(['ssl' => ['peer_name' => $peer, 'verify_peer' => true, 'verify_peer_name' => true]]);
			$socket = @stream_socket_client("tcp://$endpoint:25", $errno, $error, min(3, $remaining), STREAM_CLIENT_CONNECT, $context);
			if (!$socket)
			{
				continue;
			}

			try
			{
				if (!smtpReply($socket, 220, $deadline) || !smtpWrite($socket, "EHLO $identity\r\n", $deadline) || !smtpReply($socket, 250, $deadline))
				{
					continue;
				}

				if (!smtpWrite($socket, "STARTTLS\r\n", $deadline) || !smtpReply($socket, 220, $deadline) || !@stream_socket_enable_crypto($socket, true, STREAM_CRYPTO_METHOD_TLS_CLIENT))
				{
					continue;
				}

				foreach (["EHLO $identity" => 250, "MAIL FROM:<$sender>" => 250, "RCPT TO:<$recipient>" => 250, 'DATA' => 354] as $command => $code)
				{
					if (!smtpWrite($socket, $command . "\r\n", $deadline) || !smtpReply($socket, $code, $deadline))
					{
						continue 2;
					}
				}

				// A lost final reply can mean the receiver already accepted the message.
				return smtpWrite($socket, $message, $deadline) && smtpReply($socket, 250, $deadline);
			}
			finally
			{
				fclose($socket);
			}
		}
	}
	return false;
}
