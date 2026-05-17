package uir.ac.gestionhandicape.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import uir.ac.gestionhandicape.dao.CompteDAO;
import uir.ac.gestionhandicape.dao.EtudiantDAO;

public class AdminCreationCompteController extends AdminBaseController implements Initializable {

    @FXML private TextField nomField;
    @FXML private TextField emailField;
    @FXML private TextField numeroField;
    @FXML private ComboBox<String> handicapBox;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        handicapBox.setItems(FXCollections.observableArrayList("Visuel", "Auditif", "Moteur", "Mental", "Autre"));
    }

    @Override
    @FXML
    public void handleCreerCompte(ActionEvent event) {
        String nom = nomField.getText().trim();
        String email = emailField.getText().trim();
        String numero = numeroField.getText().trim();
        String handicap = handicapBox.getValue();
        String pass = passwordField.getText();
        String confPass = confirmPasswordField.getText();

        if (nom.isEmpty() || email.isEmpty() || numero.isEmpty() || handicap == null || pass.isEmpty() || confPass.isEmpty()) {
            afficherAttention("Champs obligatoires", "Veuillez remplir tous les champs du compte etudiant.");
            return;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            afficherAttention("Email invalide", "Veuillez saisir une adresse e-mail valide.");
            return;
        }

        if (!pass.equals(confPass)) {
            afficherErreur("Mot de passe", "Les deux mots de passe ne correspondent pas.");
            return;
        }

        String[] partiesNom = nom.split("\\s+", 2);
        String nomEtudiant = partiesNom[0];
        String prenomEtudiant = partiesNom.length > 1 ? partiesNom[1] : "";

        CompteDAO compteDAO = new CompteDAO();
        EtudiantDAO etudiantDAO = new EtudiantDAO();

        if (compteDAO.existeEmail(email) || compteDAO.existeLogin(email)) {
            afficherAttention("Email deja utilise", "Cette adresse e-mail est deja utilisee par un compte etudiant.");
            return;
        }

        if (etudiantDAO.existeCne(numero)) {
            afficherAttention("Numero deja utilise", "Ce numero etudiant existe deja dans la base de donnees.");
            return;
        }

        int idCompte = compteDAO.ajouterCompte(email, pass, email, "ETUDIANT");
        if (idCompte < 0) {
            afficherErreur("Compte", "Le compte n'a pas pu etre cree.");
            return;
        }

        boolean etudiantCree = etudiantDAO.ajouterEtudiant(
                numero,
                nomEtudiant,
                prenomEtudiant,
                handicap,
                "",
                0,
                "",
                idCompte
        );

        if (!etudiantCree) {
            compteDAO.supprimerCompte(idCompte);
            afficherErreur("Etudiant", "Le dossier etudiant n'a pas pu etre cree.");
            return;
        }

        afficherSucces("Compte cree", "Le compte etudiant de " + nom + " a ete cree avec succes.");
        handleEtudiants(event);
    }

    @Override
    @FXML
    public void handleAnnuler(ActionEvent event) {
        handleEtudiants(event);
    }
}
