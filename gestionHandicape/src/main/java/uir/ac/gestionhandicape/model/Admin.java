package uir.ac.gestionhandicape.model;

import java.time.LocalDate;

public class Admin extends Compte {

    private String matricule;
    private String nom;
    private String prenom;
    private String tel;
    private String niveauAcces;

    public Admin(String matricule, String nom, String prenom, String tel, String niveauAcces, int idCompte, String login, String motDePasse, String email, LocalDate dateCreation, boolean actif) {
        super(idCompte, login, motDePasse, email, dateCreation, actif);
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.tel = tel;
        this.niveauAcces = niveauAcces;
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    public String getMatricule() {
        return matricule;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getTel() {
        return tel;
    }

    public String getNiveauAcces() {
        return niveauAcces;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public void setNiveauAcces(String niveauAcces) {
        this.niveauAcces = niveauAcces;
    }

    @Override
    public String toString() {
        return "Admin{" + "matricule=" + matricule + ", nom=" + nom + ", prenom=" + prenom + ", tel=" + tel + ", niveauAcces=" + niveauAcces + '}';
    }
}
