package app.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

import app.dao.ExempleDao;
import app.model.Exemple;
import app.util.AppConfig;
import app.util.MetierException;
import mg.itu.etu004361.MapFile;

/** SERVICE type : validation + regles metier, puis appel du DAO.
 *  Lance MetierException ; le controleur la transforme en message. */
public class ExempleService {

    private static final List<String> EXTENSIONS = Arrays.asList("jpg", "jpeg", "png", "gif", "pdf");

    private final ExempleDao dao = new ExempleDao();

    public List<Exemple> rechercher(String terme) {
        return dao.search(terme);
    }

    public Exemple findById(int id) {
        return dao.findById(id);
    }

    public int compter() {
        return dao.count();
    }

    /** Cree si id = 0, sinon modifie. Retourne l'id. */
    public int enregistrer(Exemple e) {

        valider(e);

        if (e.getId() > 0) {
            dao.update(e);
            return e.getId();
        }

        return dao.insert(e);
    }

    public void supprimer(int id) {
        dao.delete(id);
    }

    /** Fichier facultatif : sans fichier choisi, le MapFile vaut null. */
    public void enregistrerFichier(int id, MapFile fichier) {

        if (fichier == null || fichier.getBytes() == null || fichier.getBytes().length == 0) {
            return;
        }

        String ext = fichier.getExtension() == null ? "" : fichier.getExtension().toLowerCase();

        if (!EXTENSIONS.contains(ext)) {
            throw new MetierException("Fichier : formats acceptes jpg, png, gif, pdf.");
        }

        if (fichier.getBytes().length > 5L * 1024 * 1024) {
            throw new MetierException("Fichier : 5 Mo maximum.");
        }

        try {
            Path dossier = Paths.get(AppConfig.getRequired("upload-path"));
            Files.createDirectories(dossier);
            Path ecrit = dossier.resolve("exemple" + id + "." + ext);
            Files.write(ecrit, fichier.getBytes());
            dao.updateFichier(id, ecrit.getFileName().toString());
        } catch (IOException ex) {
            throw new MetierException("Fichier : enregistrement impossible (" + ex.getMessage() + ").");
        }
    }

    private void valider(Exemple e) {

        if (e == null || isBlank(e.getNom())) {
            throw new MetierException("Le nom est obligatoire.");
        }

        if (isBlank(e.getQuantite())) {
            e.setQuantite("0");
        }

        try {
            Integer.parseInt(e.getQuantite().trim());
        } catch (NumberFormatException ex) {
            throw new MetierException("La quantite doit etre un nombre entier.");
        }

        if (isBlank(e.getDateAjout())) {
            e.setDateAjout(LocalDate.now().toString());
        }

        try {
            LocalDate.parse(e.getDateAjout());
        } catch (DateTimeParseException ex) {
            throw new MetierException("Date invalide (format AAAA-MM-JJ).");
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
