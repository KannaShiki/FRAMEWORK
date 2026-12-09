package app.dao;

import java.util.List;

import app.model.Patient;
import app.util.Db;

/** DAO Patient : uniquement du SQL. */
public class PatientDao {

    private static final String SELECT =
            "SELECT id, nom, prenom, to_char(date_naissance,'YYYY-MM-DD') AS date_naissance, "
                    + "lieu_naissance, sexe, telephone, adresse FROM patient ";

    private static Patient map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Patient p = new Patient();
        p.setId(rs.getInt("id"));
        p.setNom(rs.getString("nom"));
        p.setPrenom(rs.getString("prenom"));
        p.setDateNaissance(rs.getString("date_naissance"));
        p.setLieuNaissance(rs.getString("lieu_naissance"));
        p.setSexe(rs.getString("sexe"));
        p.setTelephone(rs.getString("telephone"));
        p.setAdresse(rs.getString("adresse"));
        return p;
    }

    /** Recherche sur le nom OU le prenom. */
    /** Tous les patients (API getAll). */
    public List<Patient> findAll() {
        return Db.query(SELECT + "ORDER BY id", PatientDao::map);
    }

    public List<Patient> search(String terme) {
        String t = "%" + (terme == null ? "" : terme.trim().toLowerCase()) + "%";
        return Db.query(SELECT + "WHERE lower(nom) LIKE ? OR lower(prenom) LIKE ? ORDER BY nom, prenom",
                PatientDao::map, t, t);
    }

    public Patient findById(int id) {
        return Db.queryOne(SELECT + "WHERE id = ?", PatientDao::map, id);
    }

    /** Retourne l'id genere. La date vide devient NULL grace a NULLIF. */
    public int insert(Patient p) {
        return Db.queryOne(
                "INSERT INTO patient (nom, prenom, date_naissance, lieu_naissance, sexe, telephone, adresse) "
                        + "VALUES (?,?,NULLIF(?,'')::date,?,?,?,?) RETURNING id",
                rs -> rs.getInt(1),
                p.getNom(), p.getPrenom(), p.getDateNaissance(), p.getLieuNaissance(),
                p.getSexe(), p.getTelephone(), p.getAdresse());
    }

    public void update(Patient p) {
        Db.update("UPDATE patient SET nom=?, prenom=?, date_naissance=NULLIF(?,'')::date, "
                        + "lieu_naissance=?, sexe=?, telephone=?, adresse=? WHERE id=?",
                p.getNom(), p.getPrenom(), p.getDateNaissance(), p.getLieuNaissance(),
                p.getSexe(), p.getTelephone(), p.getAdresse(), p.getId());
    }

    public void delete(int id) {
        Db.update("DELETE FROM patient WHERE id = ?", id);
    }

    public int count() {
        return Db.count("SELECT COUNT(*) FROM patient");
    }
}
