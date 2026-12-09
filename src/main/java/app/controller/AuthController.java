package app.controller;

import app.model.Utilisateur;
import app.service.AuthService;
import app.util.ModelAndView;
import app.util.Vues;
import mg.itu.etu004361.Session;
import mg.itu.etu004361.annotation.Controller;
import mg.itu.etu004361.annotation.Singleton;
import mg.itu.etu004361.annotation.UrlMapping;

/** Pages publiques : login / logout. Les cles de session doivent etre
 *  celles declarees par le framework (utilisateur et auth.role). */
@Controller
@Singleton
public class AuthController {

    private final AuthService service = new AuthService();

    /** Seule destination de retour acceptee : une fiche patient (evite la redirection ouverte). */
    private static String retourValide(String retour) {

        return retour != null && retour.matches("/patient/fiche\\?id=\\d+") ? retour : null;
    }

    @UrlMapping(value = "/login", method = "GET")
    public ModelAndView formulaire(String retour, Session session) {

        String cible = retourValide(retour);

        if (session.containsAttribute("utilisateur")) {
            return Vues.redirect(cible != null ? cible : "/dashboard");
        }

        ModelAndView mv = new ModelAndView("login");
        mv.addObject("retour", cible);

        return mv;
    }

    @UrlMapping(value = "/login", method = "POST")
    public ModelAndView connecter(String login, String motDePasse, String retour, Session session) {

        Utilisateur u = service.authentifier(login, motDePasse);

        if (u == null) {

            ModelAndView mv = new ModelAndView("login");
            mv.addObject("erreur", "Login ou mot de passe incorrect.");
            mv.addObject("login", login);
            mv.addObject("retour", retourValide(retour));

            return mv;
        }

        session.setAttribute("utilisateur", u.getLogin()); // auth-session-key
        session.setAttribute("auth.role", u.getRole());
        session.setAttribute("nom", u.getNom());
        session.setAttribute("patientId", u.getPatientId());

        String cible = retourValide(retour);

        return Vues.redirect(cible != null ? cible : "/dashboard");
    }

    @UrlMapping(value = "/logout", method = "GET")
    public ModelAndView deconnecter(Session session) {

        session.logout();
        session.removeAttribute("utilisateur");
        session.removeAttribute("nom");
        session.removeAttribute("patientId");
        session.removeAttribute("flash");

        return Vues.redirect("/login");
    }
}
