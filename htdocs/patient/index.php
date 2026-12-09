<?php
/**
 * Point d'entree unique du site PHP : a placer dans  htdocs/patient/
 *   http://<IP>/patient/12            fiche (URL du QR code)
 *   http://<IP>/patient/login         connexion
 * (sans URL propres : http://<IP>/patient/index.php?id=12)
 */
$config = require __DIR__ . '/config.php';
require __DIR__ . '/src/BackendClient.php';
require __DIR__ . '/src/PatientController.php';

// dossier du site dans l'URL, ex. "/patient" (le site peut etre renomme ou mis a la racine)
$base = rtrim(str_replace('\\', '/', dirname($_SERVER['SCRIPT_NAME'])), '/');

/** URL d'une page du site : url('/login') -> /patient/login */
function url(string $chemin): string
{
    global $base;
    return $base . $chemin;
}

/** VUE : inclut views/<nom>.php dans la mise en page commune. */
function vue(string $nom, array $donnees = []): void
{
    extract($donnees);
    ob_start();
    require __DIR__ . '/views/' . $nom . '.php';
    $contenu = ob_get_clean();
    require __DIR__ . '/views/layout.php';
}

/** Echappement HTML (equivalent de Html.e cote Java). */
function e($valeur): string
{
    return htmlspecialchars((string) ($valeur ?? ''), ENT_QUOTES, 'UTF-8');
}

// cookie de session propre a ce site (ne gene pas les autres applications de htdocs)
session_name('PATIENTSESS');
session_set_cookie_params(['path' => $base === '' ? '/' : $base, 'httponly' => true, 'samesite' => 'Lax']);
session_start();

$controleur = new PatientController(new BackendClient($config['backend']));
$methode = $_SERVER['REQUEST_METHOD'];

// route = ce qui suit le dossier du site : "/12", "/login", "" ...
$uri = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH) ?? '';
$route = (string) substr($uri, strlen($base));
$route = preg_replace('#^/index\.php#', '', $route);

if ($methode === 'GET' && preg_match('#^/(\d+)$#', $route, $m)) {
    $controleur->fiche((int) $m[1]);
} elseif ($methode === 'GET' && ($route === '' || $route === '/') && isset($_GET['id']) && ctype_digit((string) $_GET['id'])) {
    $controleur->fiche((int) $_GET['id']);
} elseif ($route === '/login' && $methode === 'GET') {
    $controleur->formulaire();
} elseif ($route === '/login' && $methode === 'POST') {
    $controleur->connecter();
} elseif ($route === '/logout') {
    $controleur->deconnecter();
} else {
    http_response_code(404);
    vue('erreur', ['message' => 'Page inconnue. Scannez le QR code d\'un patient.']);
}
