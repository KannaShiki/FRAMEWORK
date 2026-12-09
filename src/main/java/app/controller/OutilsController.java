package app.controller;

import java.util.UUID;

import app.util.ModelAndView;
import app.util.Roles;
import mg.itu.etu004361.Session;
import mg.itu.etu004361.annotation.Auth;
import mg.itu.etu004361.annotation.Controller;
import mg.itu.etu004361.annotation.UrlMapping;

/** Pages de test des sprints 9 et 11. */
@Controller
@Auth(roles = {Roles.ADMIN})
public class OutilsController {

    /** Sprint 9 : ouvrir dans 2 navigateurs, chacun a son compteur et son id. */
    @UrlMapping(value = "/outils/session", method = "GET")
    public ModelAndView session(Session session) {

        Integer n = (Integer) session.getAttribute("visites");
        n = n == null ? 1 : n + 1;
        session.setAttribute("visites", n);

        if (!session.containsAttribute("sessionId")) {
            session.setAttribute("sessionId", UUID.randomUUID().toString());
        }

        ModelAndView mv = new ModelAndView("outils/session");
        mv.addObject("sessionId", session.getAttribute("sessionId"));
        mv.addObject("visites", n);
        mv.addObject("utilisateur", session.getAttribute("utilisateur"));
        mv.addObject("role", session.getRole());

        return mv;
    }

    /** Sprint 11 : sans @Singleton, nouvelle instance a chaque requete :
     *  le compteur vaut toujours 1. */
    private int compteur;

    @UrlMapping(value = "/outils/compteur-requete", method = "GET")
    public String compteurParRequete() {
        compteur++;
        return "Controleur NON singleton - compteur = " + compteur + " (toujours 1)";
    }
}
