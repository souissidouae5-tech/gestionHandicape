package uir.ac.gestionhandicape.model;

import java.time.LocalDate;

public class EtudiantHandicape extends Compte {

    private String cne;
    private String nom;
    private String prenom;
    private String typeHandicape;
    private String filliere;
    private int annee;
    private String tel;

    public EtudiantHandicape(String cne, String nom, String prenom, String typeHandicape, String filliere, int annee, String tel, int idCompte, String login, String motDePasse, String email, LocalDate dateCreation, boolean actif) {
        super(idCompte, login, motDePasse, email, dateCreation, actif);
        this.cne = cne;
        this.nom = nom;
        this.prenom = prenom;
        this.typeHandicape = typeHandicape;
        this.filliere = filliere;
        this.annee = annee;
        this.tel = tel;
    }

    public EtudiantHandicape(int idCompte, String nom, String prenom, String email, String motDePasse, String cne, String typeHandicape) {
        this(cne, nom, prenom, typeHandicape, "", 0, "", idCompte, email, motDePasse, email, LocalDate.now(), true);
    }

    @Override
    public String getRole() {
        return "ETUDIANT";
    }

    public String getCne() {
        return cne;
    }

    public String getMassar() {
        return cne;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getTypeHandicape() {
        return typeHandicape;
    }

    public String getFilliere() {
        return filliere;
    }

    public int getAnnee() {
        return annee;
    }

    public String getTel() {
        return tel;
    }

    public void setCne(String cne) {
        this.cne = cne;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setTypeHandicape(String typeHandicape) {
        this.typeHandicape = typeHandicape;
    }

    public void setFilliere(String filliere) {
        this.filliere = filliere;
    }

    public void setAnnee(int annee) {
        this.annee = annee;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    @Override
    public String toString() {
        return "EtudiantHandicape{" + "cne=" + cne + ", nom=" + nom + ", prenom=" + prenom + ", typeHandicape=" + typeHandicape + ", filliere=" + filliere + ", annee=" + annee + ", tel=" + tel + '}';
    }
}
