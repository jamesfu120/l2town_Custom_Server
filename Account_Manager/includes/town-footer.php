<footer class="site-footer">
	<div class="wrap footer-content">
		<div class="footer-identity">
			<a class="brand" href="index.php"><?php if ($brandCrest !== ''): ?><img class="crest" src="<?= htmlspecialchars($brandCrest) ?>" alt=""><?php endif; ?><span><?= $brandTitle ?></span></a>
			<p><span>An independent, community-run private server.</span> <span>We have no developer or publisher ties.</span> <span>Neither endorses this server.</span></p>
		</div>
		<div class="footer-links"><h2>Player services</h2>
			<a href="<?= empty($_SESSION['account']) ? 'index.php?view=login' : 'dashboard.php' ?>">Account center</a>
			<a href="index.php?view=forgot">Recover password</a>
		</div>
		<div class="footer-links"><h2>Community</h2>
			<a href="server-rules.php">Server rules</a>
			<a href="<?= htmlspecialchars($discordInvite) ?>">Discord</a>
		</div>
	</div>
	<div class="wrap footer-fineprint"><span>Game trademarks and copyrights belong to their respective owners.</span></div>
</footer>
<script>
document.addEventListener('submit', function(event)
{
	const fields = event.target.elements;
	if (fields.passwordVerify && fields.password.value !== fields.passwordVerify.value)
	{
		event.preventDefault();
		fields.passwordVerify.setCustomValidity('Passwords must match.');
		fields.passwordVerify.reportValidity();
		fields.passwordVerify.setCustomValidity('');
	}
});
</script></body></html>
