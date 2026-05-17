package uir.ac.gestionhandicape.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextField;
import uir.ac.gestionhandicape.dao.CompteDAO;
import uir.ac.gestionhandicape.dao.EtudiantDAO;
import uir.ac.gestionhandicape.model.EtudiantHandicape;

public class ProfilController extends BaseController implements Initializable {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;

    private EtudiantHandicape etudiant;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            etudiant = new EtudiantDAO().trouverParCompte(AppSession.getIdCompte());
        } catch (RuntimeException e) {
            etudiant = null;
        }

        if (etudiant != null) {
            nomField.setText(etudiant.getNom());
            prenomField.setText(etudiant.getPrenom());
            emailField.setText(etudiant.getEmail());
            if (telephoneField != null) {
                telephoneField.setText(etudiant.getTel());
            }
        }
    }

    @Override
    @FXML
    public void handleSaveProfile(ActionEvent event) {
        if (nomField.getText().trim().isEmpty() || prenomField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty()) {
            afficherAttention("Profil incomplet", "Veuillez renseigner au minimum le nom, le prénom et l'adresse e-mail.");
            return;
        }
        if (etudiant == null) {
            afficherErreur("Profil", "Aucun profil étudiant trouvé dans la base.");
            return;
        }

        boolean etudiantModifie = new EtudiantDAO().modifierEtudiant(
                etudiant.getCne(),
                nomField.getText().trim(),
                prenomField.getText().trim(),
                etudiant.getTypeHandicape(),
                etudiant.getFilliere(),
                etudiant.getAnnee(),
                telephoneField == null ? etudiant.getTel() : telephoneField.getText().trim(),
                etudiant.getIdCompte()
        );
        boolean emailModifie = new CompteDAO().modifierEmail(etudiant.getIdCompte(), emailField.getText().trim());

        if (etudiantModifie || emailModifie) {
            afficherSucces("Profil mis à jour", "Les informations du profil ont été enregistrées dans la base.");
        } else {
            afficherErreur("Profil", "Les informations n'ont pas pu être enregistrées.");
        }
    }
}
