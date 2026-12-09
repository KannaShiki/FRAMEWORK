package app.util;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URI;
import java.nio.file.Path;
import java.util.Collections;

/**
 * Regles du QR code patient :
 *
 *   1. un QR est cree a la creation du patient ;
 *   2. contenu du QR  : http://<ip>:8080/app/patient/fiche?id=<id>
 *   3. fichier du QR  : /usr/local/cdn/patient/<id>/qrcode/<id>-qrcode.jpg
 *   4. un QR existant n'est pas ecrase automatiquement ; le programme de rattrapage
 *      peut le remplacer explicitement avec QR_REGENERER=1.
 *
 * Reglages (variables d'environnement, valeurs par defaut ci-dessous) :
 *   QR_BASE_URL  auto               (IP locale au moment de la generation; ou URL avec nom/IP)
 *   QR_PORT      8080               (port Tomcat)
 *   QR_APP_PATH  /app               (context path Tomcat)
 *   CDN_DIR      /usr/local/cdn     (voir Cdn.java)
 */
public class QrRegles {

    private QrRegles() {
    }

    /** Ce que le QR code contient (l'adresse de la fiche du patient). */
    public static String url(int patientId) {

        if (patientId <= 0) {
            throw new IllegalArgumentException("L'identifiant patient doit etre positif.");
        }

        return base() + "/patient/fiche?id=" + patientId;
    }

    /** Ou le JPG est range. */
    public static Path fichier(int patientId) {

        return Cdn.qrCode(patientId);
    }

    public static String base() {

        String configured = env("QR_BASE_URL", "auto");
        URI uri;

        if ("auto".equalsIgnoreCase(configured)) {
            String ip = adresseReseau();
            if (ip == null) {
                throw new IllegalStateException(
                        "Aucune adresse IPv4 de reseau detectee pour le QR code; configurez QR_BASE_URL.");
            }
            uri = URI.create("http://" + ip);
        } else {
            String absolute = configured.contains("://") ? configured : "http://" + configured;
            uri = URI.create(absolute);
            if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                    || uri.getHost() == null || uri.getUserInfo() != null
                    || uri.getQuery() != null || uri.getFragment() != null) {
                throw new IllegalArgumentException(
                        "QR_BASE_URL doit etre 'auto' ou une URL http(s) avec un nom d'hote valide.");
            }
        }

        int port = uri.getPort();
        if (port < 0) {
            port = Integer.parseInt(env("QR_PORT", "8080"));
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException("QR_PORT doit etre compris entre 1 et 65535.");
            }
        }

        String uriPath = uri.getPath();
        if (uriPath == null || uriPath.isEmpty() || "/".equals(uriPath)) {
            uriPath = "/app";
        }
        String appPath = env("QR_APP_PATH", uriPath);
        appPath = sansSlashFinal(appPath.startsWith("/") ? appPath : "/" + appPath);

        String authority = uri.getHost().contains(":") ? "[" + uri.getHost() + "]" : uri.getHost();
        return uri.getScheme() + "://" + authority + ":" + port + appPath;
    }

    /**
     * Adresse IPv4 de cette machine sur le reseau local (wifi ou cable).
     * Ignore localhost, docker, machines virtuelles. null si aucune.
     */
    public static String adresseReseau() {

        String autre = null;

        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {

                String nom = ni.getName();

                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()
                        || nom.startsWith("docker") || nom.startsWith("veth")
                        || nom.startsWith("br-") || nom.startsWith("virbr")
                        || nom.startsWith("tun") || nom.startsWith("tap")) {
                    continue;
                }

                for (InetAddress a : Collections.list(ni.getInetAddresses())) {

                    if (!(a instanceof Inet4Address) || a.isLoopbackAddress() || a.isLinkLocalAddress()) {
                        continue;
                    }

                    if (a.isSiteLocalAddress()) {
                        return a.getHostAddress();      // 192.168.x.x, 10.x.x.x, 172.16-31.x.x
                    }

                    if (autre == null) {
                        autre = a.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de detecter l'adresse IP du reseau.", e);
        }

        return autre;
    }

    private static String env(String nom, String defaut) {

        String v = System.getenv(nom);

        return v == null || v.trim().isEmpty() ? defaut : v.trim();
    }

    private static String sansSlashFinal(String s) {

        return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
    }
}
