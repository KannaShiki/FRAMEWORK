package app.controller;

import app.model.Exemple;
import app.service.ExempleService;
import app.util.MetierException;
import app.util.Roles;
import app.util.Vues;
import app.util.ModelAndView;
import mg.itu.etu004361.MapFile;
import mg.itu.etu004361.Session;
import mg.itu.etu004361.annotation.Auth;
import mg.itu.etu004361.annotation.Controller;
import mg.itu.etu004361.annotation.Singleton;
import mg.itu.etu004361.annotation.UrlMapping;

/**
 * CONTROLEUR type (CRUD) - a copier pour chaque module :
 *   liste (GET)  -> nouveau (GET) / modifier (GET) -> enregistrer (POST) -> redirect liste
 *   supprimer (POST)
 * Mince : pas de SQL, pas de regle metier (c'est le service).
 * @Singleton : une seule instance -> aucun etat utilisateur dans les attributs.
 * @Auth sur la classe : toutes les actions exigent d'etre connecte ;
 * une @Auth sur une methode remplace celle de la classe.
 */
@Controller
@Singleton
@Auth(roles = {Roles.ADMIN})
public class ExempleController {

    private final ExempleService service = new ExempleService();

    @UrlMapping(value = "/exemple/liste", method = "GET")
    public ModelAndView liste(String q) {

        ModelAndView mv = new ModelAndView("exemple/liste");
        mv.addObject("exemples", service.rechercher(q));
        mv.addObject("q", q == null ? "" : q);

        return mv;
    }

    @UrlMapping(value = "/exemple/nouveau", method = "GET")
    public ModelAndView nouveau() {

        return form(new Exemple(), null);
    }

    @UrlMapping(value = "/exemple/modifier", method = "GET")
    public ModelAndView modifier(int id, Session session) {

        Exemple e = service.findById(id);

        if (e == null) {
            return Vues.redirect("/exemple/liste", session, "Element introuvable.");
        }

        return form(e, null);
    }

    /** Formulaire multipart : champs "exemple.nom"... -> objet Exemple ;
     *  champ "fichier" -> MapFile. */
    @UrlMapping(value = "/exemple/enregistrer", method = "POST")
    public ModelAndView enregistrer(Exemple exemple, MapFile fichier, Session session) {

        int id;

        try {
            id = service.enregistrer(exemple);
        } catch (MetierException e) {
            return form(exemple, e.getMessage());
        }

        String message = "Enregistre.";

        try {
            service.enregistrerFichier(id, fichier);
        } catch (MetierException e) {
            message = "Enregistre, mais " + e.getMessage();
        }

        return Vues.redirect("/exemple/liste", session, message);
    }

    /** Exemple de restriction par role sur une seule action. */
    @UrlMapping(value = "/exemple/supprimer", method = "POST")
    @Auth(roles = {Roles.ADMIN})
    public ModelAndView supprimer(int id, Session session) {

        try {
            service.supprimer(id);
            return Vues.redirect("/exemple/liste", session, "Supprime.");
        } catch (MetierException e) {
            return Vues.redirect("/exemple/liste", session, e.getMessage());
        }
    }

    private ModelAndView form(Exemple e, String erreur) {

        ModelAndView mv = new ModelAndView("exemple/form");
        mv.addObject("exemple", e);
        mv.addObject("erreur", erreur);

        return mv;
    }
}
