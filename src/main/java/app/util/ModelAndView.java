package app.util;

/** Petite compatibilite d'API pour garder les vues existantes concises. */
public class ModelAndView extends mg.itu.etu004361.ModelAndView {

    public ModelAndView(String url) {
        setUrl(url);
    }

    public void addObject(String cle, Object valeur) {
        setAttribute(cle, valeur);
    }
}
