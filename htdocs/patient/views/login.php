<div class="card">
    <h1>Connexion</h1>
    <?php if (!empty($erreur)): ?><div class="err"><?= e($erreur) ?></div><?php endif; ?>
    <form method="post" action="<?= e(url('/login')) ?>">
        <?php if (!empty($retour)): ?><input type="hidden" name="retour" value="<?= e($retour) ?>"><?php endif; ?>
        <label>Login</label>
        <input type="text" name="login" autofocus>
        <label>Mot de passe</label>
        <input type="password" name="motDePasse">
        <p><button class="btn" type="submit">Se connecter</button></p>
    </form>
</div>
