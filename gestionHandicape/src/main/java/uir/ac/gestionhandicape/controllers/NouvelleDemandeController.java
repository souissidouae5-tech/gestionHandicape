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
import uir.ac.gestionhandicape.model.TypeDemande;

public class NouvelleDemandeController extends BaseController implements Initializable {

    @FXML private ComboBox<String> typeDemandeCombo;
    @FXML private TextField objetField;
    @FXML private ComboBox<String> prioriteCombo;
    @FXML private TextArea descriptionArea;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (typeDemandeCombo != null) {
            typeDemandeCombo.setItems(FXCollections.observableArrayList(
                TypeDemande.AMENAGEMENT_EXAMEN.name(),
                TypeDemande.ASSISTANCE_PEDAGOGIQUE.name(),
                TypeDemande.ACCESSIBILITE_INFRASTRUCTURE.name(),
                TypeDemande.AUTRE.name()
            ));
        }
        
        if (prioriteCombo != null) {
            prioriteCombo.setItems(FXCollections.observableArrayList("Basse", "Moyenne", "Haute", "Urgente"));
        }
    }

    @Override
    @FXML
    public void handleSubmitDemande(ActionEvent event) {
        String type = typeDemandeCombo.getValue();
        String objet = objetField.getText().trim();
        String priorite = prioriteCombo == null ? "Moyenne" : prioriteCombo.getValue();
        String description = descriptionArea.getText().trim();

        if (type == null || objet.isEmpty() || priorite == null || description.isEmpty()) {
            afficherAttention("Demande incomplète", "Veuillez remplir le type, l'objet et la description.");
            return;
        }

        uir.ac.gestionhandicape.dao.DemandeDAO demandeDAO = new uir.ac.gestionhandicape.dao.DemandeDAO();
        boolean success = demandeDAO.ajouterDemande(objet, description, type, AppSession.getIdCompte());
        
        if (success) {
            afficherSucces("Demande envoyée", "Votre demande a été soumise avec succès.");
            handleDemandes(event);
        } else {
            afficherErreur("Erreur d'enregistrement", "La demande n'a pas pu être enregistrée. Vérifiez la connexion à la base de données.");
        }
    }
}
