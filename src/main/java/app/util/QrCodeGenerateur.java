package app.util;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.Map;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

/**
 * Fabrique le QR code d'un patient en suivant les regles de QrRegles.
 * Utilise par le site (a la creation d'un patient) ET par le programme autonome
 * (rattrapage des patients qui n'ont pas encore de QR code).
 * Necessite les jars ZXing core + javase (lib/).
 */
public class QrCodeGenerateur {

    private static final int TAILLE = 400;

    private QrCodeGenerateur() {
    }

    /** Cree le QR seulement s'il est absent; les QR existants restent inchanges. */
    public static boolean genererSiAbsent(int patientId) throws IOException {

        return generer(patientId, false);
    }

    /**
     * Genere le QR du patient, avec remplacement uniquement si explicitement demande.
     * @return true si le fichier a ete cree ou remplace, false s'il existait deja
     */
    public static boolean generer(int patientId, boolean remplacer) throws IOException {

        Path fichier = QrRegles.fichier(patientId);

        if (!remplacer && Files.exists(fichier)) {
            return false;
        }

        BufferedImage image;

        try {
            Map<EncodeHintType, Object> options = new EnumMap<>(EncodeHintType.class);
            options.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            options.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            options.put(EncodeHintType.MARGIN, 2);

            BitMatrix matrice = new QRCodeWriter()
                    .encode(QrRegles.url(patientId), BarcodeFormat.QR_CODE, TAILLE, TAILLE, options);

            image = MatrixToImageWriter.toBufferedImage(matrice);

        } catch (WriterException e) {
            throw new IOException("QR code impossible a fabriquer : " + e.getMessage(), e);
        }

        Files.createDirectories(fichier.getParent());

        Path temporaire = Files.createTempFile(fichier.getParent(), fichier.getFileName().toString(), ".tmp");
        try {
            ecrireJpg(image, temporaire);
            try {
                Files.move(temporaire, fichier, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporaire, fichier, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaire);
        }

        return true;
    }

    /** JPG de qualite elevee (la qualite par defaut abime les bords du QR code). */
    private static void ecrireJpg(BufferedImage image, Path fichier) throws IOException {

        ImageWriter writer = ImageIO.getImageWritersByFormatName("jpg").next();

        ImageWriteParam param = writer.getDefaultWriteParam();
        param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        param.setCompressionQuality(0.95f);

        try (ImageOutputStream out = ImageIO.createImageOutputStream(Files.newOutputStream(fichier))) {

            writer.setOutput(out);
            writer.write(null, new IIOImage(image, null, null), param);

        } finally {
            writer.dispose();
        }
    }
}
