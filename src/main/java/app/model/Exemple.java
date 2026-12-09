package app.model;

/** MODELE type : un attribut prive + getter/setter par colonne.
 *  Types lies automatiquement par le framework : int, long, double,
 *  boolean, String, enum... PAS de Date : utiliser String "AAAA-MM-JJ". */
public class Exemple {
    private int id;
    private String nom;
    private String description;
    private String quantite;
    private String dateAjout;
    private String fichier;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getQuantite() { return quantite; }
    public void setQuantite(String quantite) { this.quantite = quantite; }
    public String getDateAjout() { return dateAjout; }
    public void setDateAjout(String dateAjout) { this.dateAjout = dateAjout; }
    public String getFichier() { return fichier; }
    public void setFichier(String fichier) { this.fichier = fichier; }
}
