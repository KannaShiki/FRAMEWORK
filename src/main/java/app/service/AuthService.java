package app.service;

import app.dao.UtilisateurDao;
import app.model.Utilisateur;
import app.util.Securite;

public class AuthService {

    private final UtilisateurDao dao = new UtilisateurDao();

    /** Retourne l'utilisateur si login + mot de passe sont bons, sinon null. */
    public Utilisateur authentifier(String login, String motDePasse) {

        if (login == null || login.trim().isEmpty() || motDePasse == null) {
            return null;
        }

        Utilisateur u = dao.findByLogin(login.trim());

        if (u == null || !u.getMotDePasse().equals(Securite.sha256(motDePasse))) {
            return null;
        }

        return u;
    }
}
