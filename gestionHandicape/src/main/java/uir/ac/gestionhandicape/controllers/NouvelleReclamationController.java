package uir.ac.gestionhandicape.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class NouvelleReclamationController extends BaseController implements Initializable {

    @FXML private TextField objetField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private TextArea contenuArea;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (typeCombo != null) {
            typeCombo.setItems(FXCollections.observableArrayList(
                "Problème technique", 
                "Comportement", 
                "Retard de traitement", 
                "Autre"
            ));
        }
    }

    @Override
    @FXML
    public void handleEnvoyer(ActionEvent event) {
        String objet = objetField.getText().trim();
        String type = typeCombo == null ? "Autre" : typeCombo.getValue();
        String contenu = contenuArea.getText().trim();

        if (objet.isEmpty() || type == null || contenu.isEmpty()) {
            afficherAttention("Réclamation incomplète", "Veuillez remplir l'objet et le contenu.");
            return;
        }

        uir.ac.gestionhandicape.dao.ReclamationDAO reclamationDAO = new uir.ac.gestionhandicape.dao.ReclamationDAO();
        boolean success = reclamationDAO.ajouterReclamation(objet, contenu, AppSession.getIdCompte());
        
        if (success) {
            afficherSucces("Réclamation envoyée", "Votre réclamation a été envoyée avec succès.");
            handleReclamations(event);
        } else {
            afficherErreur("Erreur d'enregistrement", "La réclamation n'a pas pu être enregistrée. Vérifiez la connexion à la base de données.");
        }
    }
}
