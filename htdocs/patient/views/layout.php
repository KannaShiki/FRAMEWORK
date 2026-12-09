<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Dossier patient</title>
    <link rel="stylesheet" href="<?= e(url('/style.css')) ?>">
</head>
<body>
<header>
    <span class="logo">Dossier patient</span>
    <?php if (!empty($_SESSION['jsessionid'])): ?>
        <a href="<?= e(url('/logout')) ?>">Deconnexion</a>
    <?php else: ?>
        <a href="<?= e(url('/login')) ?>">Connexion</a>
    <?php endif; ?>
</header>
<main>
<?= $contenu ?>
</main>
</body>
</html>
