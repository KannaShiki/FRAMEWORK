package app.util;

/** Erreur "normale" (donnee invalide, doublon...) : le controleur la
 *  attrape et reaffiche le formulaire avec le message. */
public class MetierException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public MetierException(String message) {
        super(message);
    }
}
