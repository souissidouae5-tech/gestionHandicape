package uir.ac.gestionhandicape.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import uir.ac.gestionhandicape.dao.CompteDAO;
import uir.ac.gestionhandicape.dao.EtudiantDAO;
import uir.ac.gestionhandicape.model.EtudiantHandicape;

public class AdminModifierEtudiantController extends AdminBaseController implements Initializable {

    private static EtudiantHandicape etudiantSelectionne;

    @FXML private TextField numeroField;
    @FXML private ComboBox<String> statutCombo;
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;
    @FXML private TextField filiereField;
    @FXML private TextField niveauField;
    @FXML private ComboBox<String> handicapCombo;

    public static void setEtudiantSelectionne(EtudiantHandicape etudiant) {
        etudiantSelectionne = etudiant;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (statutCombo != null) {
            statutCombo.setItems(FXCollections.observableArrayList("Actif", "Suspendu", "Archivé"));
        }
        if (handicapCombo != null) {
            handicapCombo.setItems(FXCollections.observableArrayList("Moteur", "Visuel", "Auditif", "Autre"));
        }
        chargerEtudiantSelectionne();
    }

    @Override
    @FXML
    public void handleAnnuler(ActionEvent event) {
        if (confirmer("Annuler", "Voulez-vous quitter sans enregistrer les modifications ?")) {
            ouvrirVue(event, "AdminEtudiants.fxml");
        }
    }

    @Override
    @FXML
    public void handleSave(ActionEvent event) {
        if (numeroField.getText().trim().isEmpty() || nomField.getText().trim().isEmpty() || prenomField.getText().trim().isEmpty() || emailField.getText().trim().isEmpty()) {
            afficherAttention("Informations incomplètes", "Veuillez renseigner le numéro étudiant, le nom, le prénom et l'adresse e-mail.");
            return;
        }

        if (!emailField.getText().trim().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            afficherAttention("Email invalide", "Veuillez saisir une adresse e-mail valide.");
            return;
        }

        if (etudiantSelectionne == null) {
            afficherErreur("Étudiant", "Aucun étudiant sélectionné.");
            return;
        }

        int annee = lireEntier(niveauField == null ? "" : niveauField.getText().trim());
        boolean etudiantModifie = new EtudiantDAO().modifierEtudiant(
                numeroField.getText().trim(),
                nomField.getText().trim(),
                prenomField.getText().trim(),
                handicapCombo == null || handicapCombo.getValue() == null ? "" : handicapCombo.getValue(),
                filiereField == null ? "" : filiereField.getText().trim(),
                annee,
                telephoneField == null ? "" : telephoneField.getText().trim(),
                etudiantSelectionne.getIdCompte()
        );
        boolean emailModifie = new CompteDAO().modifierEmail(etudiantSelectionne.getIdCompte(), emailField.getText().trim());

        if (etudiantModifie || emailModifie) {
            afficherSucces("Étudiant modifié", "Les informations de l'étudiant ont été enregistrées dans la base.");
            ouvrirVue(event, "AdminEtudiants.fxml");
        } else {
            afficherErreur("Erreur", "Les informations n'ont pas pu être enregistrées.");
        }
    }

    private void chargerEtudiantSelectionne() {
        if (etudiantSelectionne == null) {
            return;
        }

        numeroField.setText(etudiantSelectionne.getCne());
        nomField.setText(etudiantSelectionne.getNom());
        prenomField.setText(etudiantSelectionne.getPrenom());
        emailField.setText(etudiantSelectionne.getEmail());
        if (telephoneField != null) telephoneField.setText(etudiantSelectionne.getTel());
        if (filiereField != null) filiereField.setText(etudiantSelectionne.getFilliere());
        if (niveauField != null) niveauField.setText(String.valueOf(etudiantSelectionne.getAnnee()));
        if (handicapCombo != null) handicapCombo.setValue(etudiantSelectionne.getTypeHandicape());
        if (statutCombo != null) statutCombo.setValue(etudiantSelectionne.isActif() ? "Actif" : "Suspendu");
    }

    private int lireEntier(String valeur) {
        try {
            return Integer.parseInt(valeur);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
