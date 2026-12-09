<?php
/** CONTROLEUR : /patient/{id}, /login, /logout. Mince : il appelle le backend puis choisit la vue. */
class PatientController
{
    private BackendClient $backend;

    public function __construct(BackendClient $backend)
    {
        $this->backend = $backend;
    }

    /** Seule destination de retour acceptee : une fiche ("/12"), pour eviter la redirection ouverte. */
    private static function retourValide(?string $retour): ?string
    {
        return $retour !== null && preg_match('#^/\d+$#', $retour) ? $retour : null;
    }

    /** URL du QR code : /patient/{id} */
    public function fiche(int $id): void
    {
        $fiche = $this->backend->fiche($id, $_SESSION['jsessionid'] ?? null);

        if ($fiche === null) {
            http_response_code(503);
            vue('erreur', ['message' => 'Service indisponible : le backend ne repond pas.']);
            return;
        }

        if (isset($fiche['erreur'])) {
            http_response_code(404);
            vue('erreur', ['message' => 'Patient introuvable : ce QR code ne correspond a aucun patient.']);
            return;
        }

        // session backend expiree : on oublie le cookie, la fiche recue est deja "public"
        if (($fiche['role'] ?? 'PUBLIC') === 'PUBLIC') {
            unset($_SESSION['jsessionid']);
        }

        vue('patient', ['fiche' => $fiche]);
    }

    public function formulaire(): void
    {
        vue('login', [
            'erreur' => null,
            'retour' => self::retourValide($_GET['retour'] ?? null),
        ]);
    }

    public function connecter(): void
    {
        $retour = self::retourValide($_POST['retour'] ?? null);
        $jsessionid = $this->backend->connecter(trim($_POST['login'] ?? ''), $_POST['motDePasse'] ?? '');

        if ($jsessionid === null) {
            http_response_code(503);
            vue('login', ['erreur' => 'Service indisponible : le backend ne repond pas.', 'retour' => $retour]);
            return;
        }

        if ($jsessionid === '') {
            vue('login', ['erreur' => 'Login ou mot de passe incorrect.', 'retour' => $retour]);
            return;
        }

        session_regenerate_id(true);
        $_SESSION['jsessionid'] = $jsessionid;

        header('Location: ' . url($retour ?? '/'));
    }

    public function deconnecter(): void
    {
        if (!empty($_SESSION['jsessionid'])) {
            $this->backend->deconnecter($_SESSION['jsessionid']);
        }

        $_SESSION = [];
        session_destroy();

        header('Location: ' . url('/login'));
    }
}
