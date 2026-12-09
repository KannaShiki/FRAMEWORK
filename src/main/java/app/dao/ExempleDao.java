package app.dao;

import java.util.List;

import app.model.Exemple;
import app.util.Db;

/** DAO type : uniquement du SQL. Dates en String + cast SQL (?::date). */
public class ExempleDao {

    private static final String SELECT =
            "SELECT id, nom, description, quantite, "
                    + "to_char(date_ajout,'YYYY-MM-DD') AS date_ajout, fichier FROM exemple ";

    private static Exemple map(java.sql.ResultSet rs) throws java.sql.SQLException {
        Exemple e = new Exemple();
        e.setId(rs.getInt("id"));
        e.setNom(rs.getString("nom"));
        e.setDescription(rs.getString("description"));
        e.setQuantite(rs.getString("quantite"));
        e.setDateAjout(rs.getString("date_ajout"));
        e.setFichier(rs.getString("fichier"));
        return e;
    }

    public List<Exemple> search(String terme) {
        String t = "%" + (terme == null ? "" : terme.trim().toLowerCase()) + "%";
        return Db.query(SELECT + "WHERE lower(nom) LIKE ? ORDER BY nom", ExempleDao::map, t);
    }

    public Exemple findById(int id) {
        return Db.queryOne(SELECT + "WHERE id = ?", ExempleDao::map, id);
    }

    /** Retourne l'id genere. */
    public int insert(Exemple e) {
        return Db.queryOne(
                "INSERT INTO exemple (nom, description, quantite, date_ajout) "
                        + "VALUES (?,?,?::int,?::date) RETURNING id",
                rs -> rs.getInt(1),
                e.getNom(), e.getDescription(), e.getQuantite(), e.getDateAjout());
    }

    public void update(Exemple e) {
        Db.update("UPDATE exemple SET nom=?, description=?, quantite=?::int, date_ajout=?::date WHERE id=?",
                e.getNom(), e.getDescription(), e.getQuantite(), e.getDateAjout(), e.getId());
    }

    public void updateFichier(int id, String fichier) {
        Db.update("UPDATE exemple SET fichier=? WHERE id=?", fichier, id);
    }

    public void delete(int id) {
        Db.update("DELETE FROM exemple WHERE id = ?", id);
    }

    public int count() {
        return Db.count("SELECT COUNT(*) FROM exemple");
    }
}
