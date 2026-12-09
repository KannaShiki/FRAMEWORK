package app.dao;

import java.util.List;

import app.model.Utilisateur;
import app.util.Db;

public class UtilisateurDao {

    private static final String SELECT =
            "SELECT id, login, mot_de_passe, nom, role, patient_id FROM utilisateur ";

    private static Utilisateur map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setLogin(rs.getString("login"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setNom(rs.getString("nom"));
        u.setRole(rs.getString("role"));
        int pid = rs.getInt("patient_id");
        u.setPatientId(rs.wasNull() ? null : pid);
        return u;
    }

    public List<Utilisateur> findAll() {
        return Db.query(SELECT + "ORDER BY login", UtilisateurDao::map);
    }

    public Utilisateur findByLogin(String login) {
        return Db.queryOne(SELECT + "WHERE login = ?", UtilisateurDao::map, login);
    }

    public void insert(Utilisateur u) {
        Db.update("INSERT INTO utilisateur (login, mot_de_passe, nom, role, patient_id) VALUES (?,?,?,?,?)",
                u.getLogin(), u.getMotDePasse(), u.getNom(), u.getRole(), u.getPatientId());
    }

    public void delete(int id) {
        Db.update("DELETE FROM utilisateur WHERE id = ?", id);
    }
}
