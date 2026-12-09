package app.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.dao.PatientDao;
import app.dao.UtilisateurDao;
import app.model.Patient;
import app.model.Utilisateur;
import app.util.Cdn;
import app.util.MetierException;
import app.util.QrCodeGenerateur;
import app.util.Roles;
import app.util.Securite;

/** SERVICE Patient : validation + regles metier (qui voit quoi), puis appel des DAO. */
public class PatientService {

    private final PatientDao dao = new PatientDao();
    private final UtilisateurDao utilisateurs = new UtilisateurDao();

    public List<Patient> tous() {
        return dao.findAll();
    }

    public List<Patient> rechercher(String terme) {
        return dao.search(terme);
    }

    public Patient findById(int id) {
        return dao.findById(id);
    }

    public int compter() {
        return dao.count();
    }

    /**
     * Regle d'acces a la fiche COMPLETE :
     * un MEDECIN voit tout le monde ; un PATIENT voit uniquement sa propre fiche ;
     * tous les autres (visiteur non connecte, ADMIN, USER) ne voient que la fiche publique.
     */
    public boolean peutVoirDossier(String role, Integer patientIdSession, int id) {

        if (Roles.MEDECIN.equals(role)) {
            return true;
        }

        return Roles.PATIENT.equals(role)
                && patientIdSession != null
                && patientIdSession == id;
    }

    /**
     * Fiche d'un patient pour l'API, adaptee a QUI regarde (meme regle que la page web) :
     *   niveau "public"  -> etat civil seulement
     *   niveau "complet" -> + telephone et adresse
     * "role" = role de l'appelant ("PUBLIC" s'il n'est pas connecte).
     * Retourne null si le patient n'existe pas.
     * Le client (ex: la page PHP du QR code) n'a donc rien a decider : il affiche ce qu'il recoit.
     */
    public Map<String, Object> fichePourApi(int id, String role, Integer patientIdSession) {

        Patient p = dao.findById(id);

        if (p == null) {
            return null;
        }

        boolean complet = peutVoirDossier(role, patientIdSession, id);

        Map<String, Object> fiche = new LinkedHashMap<>();
        fiche.put("id", p.getId());
        fiche.put("niveau", complet ? "complet" : "public");
        fiche.put("role", role == null ? "PUBLIC" : role);
        fiche.put("nom", p.getNom());
        fiche.put("prenom", p.getPrenom());
        fiche.put("dateNaissance", p.getDateNaissance());
        fiche.put("lieuNaissance", p.getLieuNaissance());
        fiche.put("sexe", p.getSexe());

        if (complet) {
            fiche.put("telephone", p.getTelephone());
            fiche.put("adresse", p.getAdresse());
        }

        return fiche;
    }

    /** Cree si id = 0, sinon modifie. Retourne l'id. */
    public int enregistrer(Patient p) {
        return enregistrer(p, null, null);
    }

    /**
     * A la creation seulement : si un login est donne, un compte PATIENT lie a la fiche
     * est cree en meme temps.
     */
    public int enregistrer(Patient p, String login, String motDePasse) {

        valider(p);

        if (p.getId() > 0) {
            dao.update(p);
            return p.getId();
        }

        boolean avecCompte = login != null && !login.trim().isEmpty();

        if (avecCompte) {
            validerCompte(login, motDePasse);
        }

        int id = dao.insert(p);

        // regle : chaque nouveau patient recoit tout de suite son QR code (voir QrRegles)
        genererQrCode(id);

        if (avecCompte) {

            Utilisateur u = new Utilisateur();
            u.setLogin(login.trim());
            u.setMotDePasse(Securite.sha256(motDePasse));
            u.setNom(p.getPrenom() + " " + p.getNom());
            u.setRole(Roles.PATIENT);
            u.setPatientId(id);

            utilisateurs.insert(u);
        }

        return id;
    }

    /**
     * Cree le QR code du patient s'il n'existe pas. Ne fait jamais echouer l'enregistrement :
     * si le dossier n'est pas ecriture-autorise, le patient existe quand meme et le QR sera
     * cree plus tard par ./qrcode.sh. Retourne true si le QR existe apres l'appel.
     */
    public boolean genererQrCode(int id) {

        try {
            QrCodeGenerateur.genererSiAbsent(id);
        } catch (Exception | LinkageError e) {
            System.err.println("[QR] patient " + id + " : QR non genere (" + e + ")");
        }

        return qrCodeExiste(id);
    }

    public boolean qrCodeExiste(int id) {
        return Files.exists(Cdn.qrCode(id));
    }

    public void supprimer(int id) {
        dao.delete(id);   // le compte lie est supprime par ON DELETE CASCADE
    }

    /**
     * QR code du patient sous forme d'URL "data:" (affichable dans un <img>),
     * ou null s'il n'a pas encore ete genere par le programme autonome.
     */
    public String qrCodeDataUri(int id) {

        Path fichier = Cdn.qrCode(id);

        if (!Files.isReadable(fichier)) {
            return null;
        }

        try {
            return "data:image/jpeg;base64,"
                    + Base64.getEncoder().encodeToString(Files.readAllBytes(fichier));
        } catch (IOException e) {
            return null;
        }
    }

    private void validerCompte(String login, String motDePasse) {

        if (login.trim().length() < 3) {
            throw new MetierException("Le login doit avoir au moins 3 caracteres.");
        }

        if (motDePasse == null || motDePasse.length() < 6) {
            throw new MetierException("Le mot de passe doit avoir au moins 6 caracteres.");
        }

        if (utilisateurs.findByLogin(login.trim()) != null) {
            throw new MetierException("Ce login existe deja.");
        }
    }

    private void valider(Patient p) {

        if (p == null || isBlank(p.getNom())) {
            throw new MetierException("Le nom est obligatoire.");
        }

        if (isBlank(p.getPrenom())) {
            throw new MetierException("Le prenom est obligatoire.");
        }

        if (isBlank(p.getSexe()) || !("M".equals(p.getSexe()) || "F".equals(p.getSexe()))) {
            throw new MetierException("Le sexe est obligatoire (M ou F).");
        }

        // nettoyage : on stocke des valeurs trimees
        p.setNom(p.getNom().trim());
        p.setPrenom(p.getPrenom().trim());

        if (isBlank(p.getDateNaissance())) {
            p.setDateNaissance("");
        } else {
            try {
                LocalDate d = LocalDate.parse(p.getDateNaissance().trim());

                if (d.isAfter(LocalDate.now())) {
                    throw new MetierException("La date de naissance ne peut pas etre dans le futur.");
                }

                p.setDateNaissance(d.toString());

            } catch (DateTimeParseException ex) {
                throw new MetierException("Date de naissance invalide (format AAAA-MM-JJ).");
            }
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
