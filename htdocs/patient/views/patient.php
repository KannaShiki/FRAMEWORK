<?php $complet = ($fiche['niveau'] ?? 'public') === 'complet'; ?>
<div class="card">
    <h1>Patient n&deg;<?= e($fiche['id']) ?></h1>
    <h2>Etat civil</h2>
    <p><b>Nom :</b> <?= e($fiche['nom'] ?? '') ?></p>
    <p><b>Prenom :</b> <?= e($fiche['prenom'] ?? '') ?></p>
    <p><b>Date de naissance :</b> <?= e($fiche['dateNaissance'] ?? '') ?></p>
    <p><b>Lieu de naissance :</b> <?= e($fiche['lieuNaissance'] ?? '') ?></p>
    <p><b>Sexe :</b> <?= ($fiche['sexe'] ?? '') === 'M' ? 'Masculin' : 'Feminin' ?></p>

    <?php if ($complet): ?>
        <h2>Contact</h2>
        <p><b>Telephone :</b> <?= e($fiche['telephone'] ?? '') ?></p>
        <p><b>Adresse :</b> <?= e($fiche['adresse'] ?? '') ?></p>
        <p class="muted">Dossier complet (connecte : <?= e($fiche['role']) ?>)</p>
    <?php elseif (($fiche['role'] ?? 'PUBLIC') === 'PUBLIC'): ?>
        <hr>
        <p class="muted">Le dossier complet est reserve au medecin et au patient.</p>
        <p><a class="btn" href="<?= e(url('/login?retour=/' . $fiche['id'])) ?>">Se connecter pour voir le dossier complet</a></p>
    <?php else: ?>
        <hr>
        <p class="muted">Votre compte n'a pas acces au dossier complet de ce patient.</p>
    <?php endif; ?>
</div>
