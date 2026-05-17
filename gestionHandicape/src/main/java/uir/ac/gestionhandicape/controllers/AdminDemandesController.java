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
import uir.ac.gestionhandicape.dao.DemandeDAO;
import uir.ac.gestionhandicape.model.Demande;

public class AdminDemandesController extends AdminBaseController implements Initializable {

    @FXML private TableView<Demande> adminDemandesTable;
    @FXML private TableColumn<Demande, String> colRef;
    @FXML private TableColumn<Demande, String> colEtudiant;
    @FXML private TableColumn<Demande, String> colType;
    @FXML private TableColumn<Demande, String> colDate;
    @FXML private TableColumn<Demande, String> colPriorite;
    @FXML private TableColumn<Demande, String> colStatut;
    @FXML private TableColumn<Demande, String> colActions;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colRef.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getId())));
        colEtudiant.setCellValueFactory(cellData -> new SimpleStringProperty(nomEtudiant(cellData.getValue())));
        colType.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getType().name()));
        colDate.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getDateCreation())));
        colPriorite.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPriorite()));
        colStatut.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatut().name()));
        colActions.setCellValueFactory(cellData -> new SimpleStringProperty("Voir"));

        adminDemandesTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1 && adminDemandesTable.getSelectionModel().getSelectedItem() != null) {
                afficherDetailsDemande(adminDemandesTable.getSelectionModel().getSelectedItem());
            }
        });

        chargerDemandes();
    }

    @Override
    @FXML
    public void handleVoir(ActionEvent event) {
        Demande demande = adminDemandesTable.getSelectionModel().getSelectedItem();
        if (demande == null) {
            afficherMessage("Sélection requise", "Veuillez sélectionner une demande.");
            return;
        }
        afficherDetailsDemande(demande);
    }

    @Override
    @FXML
    public void handleAccept(ActionEvent event) {
        changerStatutSelection("TRAITEE", "Demande acceptée");
    }

    @Override
    @FXML
    public void handleReject(ActionEvent event) {
        changerStatutSelection("REJETEE", "Demande refusée");
    }

    private void changerStatutSelection(String statut, String message) {
        Demande demande = adminDemandesTable.getSelectionModel().getSelectedItem();
        if (demande == null) {
            afficherAttention("Sélection requise", "Veuillez sélectionner une demande.");
            return;
        }

        if (new DemandeDAO().modifierStatut(demande.getId(), statut)) {
            afficherSucces(message, "Le statut a été mis à jour dans la base de données.");
            chargerDemandes();
        } else {
            afficherErreur("Erreur", "Le statut n'a pas pu être mis à jour.");
        }
    }

    private void chargerDemandes() {
        try {
            ObservableList<Demande> data = FXCollections.observableArrayList(new DemandeDAO().listerDemandes());
            adminDemandesTable.setItems(data);
        } catch (RuntimeException e) {
            adminDemandesTable.setItems(FXCollections.observableArrayList());
        }
    }

    private String nomEtudiant(Demande demande) {
        return demande.getEtudiant() == null
                ? "Non renseigné"
                : demande.getEtudiant().getNom() + " " + demande.getEtudiant().getPrenom();
    }

    private void afficherDetailsDemande(Demande demande) {
        String etudiant = demande.getEtudiant() == null
                ? "Non renseigné"
                : demande.getEtudiant().getNom() + " " + demande.getEtudiant().getPrenom();

        String contenu =
                "Référence : DEM-" + demande.getId() + "\n" +
                "Type : " + demande.getType() + "\n" +
                "Étudiant : " + etudiant + "\n" +
                "Objet : " + demande.getTitre() + "\n" +
                "Description : " + demande.getDescription() + "\n" +
                "Date : " + demande.getDateCreation() + "\n" +
                "Priorité : " + demande.getPriorite() + "\n" +
                "Statut : " + demande.getStatut() + "\n" +
                "Détail : Demande consultable par le service administratif.\n" +
                "Décision / suivi : En attente de traitement.";

        afficherMessage("Détails de la demande", contenu);
    }

    private void afficherMessage(String titre, String contenu) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(contenu);
        alert.showAndWait();
    }
}
