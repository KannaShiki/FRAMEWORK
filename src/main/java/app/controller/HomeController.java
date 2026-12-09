package app.controller;

import app.util.ModelAndView;
import app.util.Vues;
import mg.itu.etu004361.Session;
import mg.itu.etu004361.annotation.Controller;
import mg.itu.etu004361.annotation.UrlMapping;

/** Page d'accueil publique : aiguille vers /dashboard ou /login. */
@Controller
public class HomeController {

    @UrlMapping(value = "/", method = "GET")
    public ModelAndView accueil(Session session) {

        return Vues.redirect(session.containsAttribute("utilisateur") ? "/dashboard" : "/login");
    }
}
