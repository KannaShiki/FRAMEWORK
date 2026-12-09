package app.util;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Emplacement des fichiers generes (CDN local).
 *   /usr/local/cdn/patient/[id]/qrcode/[id]-qrcode.jpg
 * La racine peut etre changee avec la variable d'environnement CDN_DIR.
 * Utilise par le site (affichage) ET par le programme autonome (ecriture) :
 * un seul endroit definit le chemin, donc les deux ne peuvent pas diverger.
 */
public class Cdn {

    public static final String RACINE_PAR_DEFAUT = "/usr/local/cdn";

    private Cdn() {
    }

    public static Path racine() {

        String dir = System.getenv("CDN_DIR");

        return Paths.get(dir == null || dir.trim().isEmpty() ? RACINE_PAR_DEFAUT : dir.trim());
    }

    public static Path qrCode(int patientId) {

        return racine()
                .resolve("patient")
                .resolve(String.valueOf(patientId))
                .resolve("qrcode")
                .resolve(patientId + "-qrcode.jpg");
    }
}
