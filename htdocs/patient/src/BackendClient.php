<?php
/**
 * MODELE (acces aux donnees) : parle au backend Java par HTTP.
 * Le backend decide qui a le droit de voir quoi ; ici on ne fait que transmettre
 * la session (cookie JSESSIONID) de la personne connectee.
 */
class BackendClient
{
    private string $base;

    public function __construct(string $base)
    {
        $this->base = $base;
    }

    /**
     * Fiche d'un patient : GET /api/patient?id={id}
     * Retourne un tableau (niveau "public" ou "complet"), ou null si le backend est injoignable.
     * Patient inconnu -> ['erreur' => 'introuvable'].
     */
    public function fiche(int $id, ?string $jsessionid): ?array
    {
        $reponse = $this->requete('GET', '/api/patient?id=' . $id, null, $jsessionid);

        if ($reponse === null || $reponse['status'] !== 200) {
            return null;
        }

        $json = json_decode($reponse['corps'], true);

        return is_array($json) ? $json : null;
    }

    /**
     * Connexion : POST /login (formulaire du backend). Succes = redirection 302.
     * Retourne le JSESSIONID a garder, '' si identifiants faux, null si backend injoignable.
     */
    public function connecter(string $login, string $motDePasse): ?string
    {
        $reponse = $this->requete(
            'POST',
            '/login',
            http_build_query(['login' => $login, 'motDePasse' => $motDePasse]),
            null
        );

        if ($reponse === null) {
            return null;
        }

        if ($reponse['status'] !== 302) {
            return '';          // le backend reaffiche le formulaire : login ou mot de passe faux
        }

        if (preg_match('/^Set-Cookie:\s*JSESSIONID=([^;\s]+)/mi', $reponse['entetes'], $m)) {
            return $m[1];
        }

        return '';
    }

    /** Deconnexion cote backend (sans importance si ca echoue). */
    public function deconnecter(string $jsessionid): void
    {
        $this->requete('GET', '/logout', null, $jsessionid);
    }

    /** @return array{status:int, entetes:string, corps:string}|null */
    private function requete(string $methode, string $chemin, ?string $corps, ?string $jsessionid): ?array
    {
        $ch = curl_init($this->base . $chemin);

        $entetes = [];
        if ($jsessionid) {
            $entetes[] = 'Cookie: JSESSIONID=' . $jsessionid;
        }
        if ($methode === 'POST') {
            curl_setopt($ch, CURLOPT_POST, true);
            curl_setopt($ch, CURLOPT_POSTFIELDS, $corps ?? '');
            $entetes[] = 'Content-Type: application/x-www-form-urlencoded';
        }

        curl_setopt_array($ch, [
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_HEADER         => true,
            CURLOPT_FOLLOWLOCATION => false,   // on veut voir le 302 du login
            CURLOPT_CONNECTTIMEOUT => 3,
            CURLOPT_TIMEOUT        => 8,
            CURLOPT_HTTPHEADER     => $entetes,
        ]);

        $brut = curl_exec($ch);

        if ($brut === false) {
            curl_close($ch);
            return null;
        }

        $status = (int) curl_getinfo($ch, CURLINFO_RESPONSE_CODE);
        $tailleEntetes = (int) curl_getinfo($ch, CURLINFO_HEADER_SIZE);
        curl_close($ch);

        return [
            'status'  => $status,
            'entetes' => substr($brut, 0, $tailleEntetes),
            'corps'   => substr($brut, $tailleEntetes),
        ];
    }
}
