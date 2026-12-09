package app.util;

/** Constantes de roles : @Auth(roles = {Roles.MEDECIN}).
 *  PUBLIC n'est pas un role de session : c'est le visiteur non connecte
 *  (celui qui scanne un QR code). */
public class Roles {

    public static final String ADMIN = "ADMIN";
    public static final String USER = "USER";
    public static final String MEDECIN = "MEDECIN";
    public static final String PATIENT = "PATIENT";

    private Roles() {
    }
}
