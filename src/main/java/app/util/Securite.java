package app.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class Securite {

    private Securite() {
    }

    /** SHA-256 en hexadecimal (meme resultat que encode(sha256(...),'hex') de PostgreSQL). */
    public static String sha256(String texte) {

        try {

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] h = md.digest(texte.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();

            for (byte b : h) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();

        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
