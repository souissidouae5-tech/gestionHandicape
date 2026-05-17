package uir.ac.gestionhandicape.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import uir.ac.gestionhandicape.dao.ReclamationDAO;
import uir.ac.gestionhandicape.model.Reclamation;

public class AdminReclamationsController extends AdminBaseController implements Initializable {

    @FXML private TableView<Reclamation> adminReclamationsTable;
    @FXML private TableColumn<Reclamation, String> colRef;
    @FXML private TableColumn<Reclamation, String> colEtudiant;
    @FXML private TableColumn<Reclamation, String> colType;
    @FXML private TableColumn<Reclamation, String> colDate;
    @FXML private TableColumn<Reclamation, String> colPriorite;
    @FXML private TableColumn<Reclamation, String> colStatut;
    @FXML private TableColumn<Reclamation, String> colActions;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colRef.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getId())));
        colEtudiant.setCellValueFactory(cellData -> new SimpleStringProperty(nomEtudiant(cellData.getValue())));
        colType.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getObjet()));
        colDate.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getDateCreation())));
        colPriorite.setCellValueFactory(cellData -> new SimpleStringProperty("Moyenne"));
        colStatut.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatut().name()));
        colActions.setCellValueFactory(cellData -> new SimpleStringProperty("Voir"));

        adminReclamationsTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1 && adminReclamationsTable.getSelectionModel().getSelectedItem() != null) {
                afficherDetailsReclamation(adminReclamationsTable.getSelectionModel().getSelectedItem());
            }
        });

        chargerReclamations();
    }

    @Override
    @FXML
    public void handleVoir(ActionEvent event) {
        Reclamation reclamation = adminReclamationsTable.getSelectionModel().getSelectedItem();
        if (reclamation == null) {
            afficherMessage("Sélection requise", "Veuillez sélectionner une réclamation.");
            return;
        }
        afficherDetailsReclamation(reclamation);
    }

    @Override
    @FXML
    public void handleResolve(ActionEvent event) {
        changerStatutSelection("RESOLUE", "Réclamation résolue");
    }

    @Override
    @FXML
    public void handleReject(ActionEvent event) {
        changerStatutSelection("FERMEE", "Réclamation fermée");
    }

    private void changerStatutSelection(String statut, String message) {
        Reclamation reclamation = adminReclamationsTable.getSelectionModel().getSelectedItem();
        if (reclamation == null) {
            afficherAttention("Sélection requise", "Veuillez sélectionner une réclamation.");
            return;
        }

        if (new ReclamationDAO().modifierStatut(reclamation.getId(), statut, null)) {
            afficherSucces(message, "Le statut a été mis à jour dans la base de données.");
            chargerReclamations();
        } else {
            afficherErreur("Erreur", "Le statut n'a pas pu être mis à jour.");
        }
    }

    private void chargerReclamations() {
        try {
            ObservableList<Reclamation> data = FXCollections.observableArrayList(new ReclamationDAO().listerReclamations());
            adminReclamationsTable.setItems(data);
        } catch (RuntimeException e) {
            adminReclamationsTable.setItems(FXCollections.observableArrayList());
        }
    }

    private String nomEtudiant(Reclamation reclamation) {
        return reclamation.getEtudiant() == null
                ? "Non renseigné"
                : reclamation.getEtudiant().getNom() + " " + reclamation.getEtudiant().getPrenom();
    }

    private void afficherDetailsReclamation(Reclamation reclamation) {
        String etudiant = reclamation.getEtudiant() == null
                ? "Non renseigné"
                : reclamation.getEtudiant().getNom() + " " + reclamation.getEtudiant().getPrenom();

        String suivi = reclamation.getReponseAdministrative() == null
                ? "En attente de suivi administratif."
                : reclamation.getReponseAdministrative();

        String contenu =
                "Référence : REC-" + reclamation.getId() + "\n" +
                "Type : Réclamation\n" +
                "Étudiant : " + etudiant + "\n" +
                "Objet : " + reclamation.getObjet() + "\n" +
                "Description : " + reclamation.getContenu() + "\n" +
                "Date : " + reclamation.getDateCreation() + "\n" +
                "Priorité : Moyenne\n" +
                "Statut : " + reclamation.getStatut() + "\n" +
                "Détail : Réclamation consultable par l'administration.\n" +
                "Décision / suivi : " + suivi;

        afficherMessage("Détails de la réclamation", contenu);
    }

    private void afficherMessage(String titre, String contenu) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(contenu);
        alert.showAndWait();
    }
}
