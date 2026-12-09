package app.util;

import mg.itu.etu004361.Session;

/**
 * Le framework ne sait pas faire de redirection : on forward vers
 * WEB-INF/views/redirect.jsp qui fait response.sendRedirect(...).
 * Resultat : apres un POST reussi, F5 ne renvoie plus le formulaire.
 */
public class Vues {

    /** Cle de session du message "flash" affiche une fois par includes/header.jsp. */
    public static final String FLASH = "flash";

    private Vues() {
    }

    public static ModelAndView redirect(String url) {

        ModelAndView mv = new ModelAndView("redirect");
        mv.addObject("to", url);

        return mv;
    }

    public static ModelAndView redirect(String url, Session session, String message) {

        session.setAttribute(FLASH, message);

        return redirect(url);
    }
}
