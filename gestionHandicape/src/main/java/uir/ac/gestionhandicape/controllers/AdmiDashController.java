package uir.ac.gestionhandicape.controllers;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import uir.ac.gestionhandicape.dao.DemandeDAO;
import uir.ac.gestionhandicape.dao.EtudiantDAO;
import uir.ac.gestionhandicape.dao.NotificationDAO;
import uir.ac.gestionhandicape.dao.ReclamationDAO;
import uir.ac.gestionhandicape.model.Demande;
import uir.ac.gestionhandicape.model.EtudiantHandicape;
import uir.ac.gestionhandicape.model.Reclamation;
import uir.ac.gestionhandicape.model.StatutDemande;
import uir.ac.gestionhandicape.model.StatutReclamation;

public class AdmiDashController extends AdminBaseController implements Initializable {

    @FXML private Label dateLabel;
    @FXML private Label totalLabel;
    @FXML private Label enAttenteLabel;
    @FXML private Label traiteeLabel;
    @FXML private Label rejeteeLabel;
    @FXML private Label etudiantLabel;

    @FXML private TableView<Reclamation> reclamationsTable;
    @FXML private TableColumn<Reclamation, String> colId;
    @FXML private TableColumn<Reclamation, String> colEtudiant;
    @FXML private TableColumn<Reclamation, String> colType;
    @FXML private TableColumn<Reclamation, String> colDate;
    @FXML private TableColumn<Reclamation, String> colStatut;
    @FXML private TableColumn<Reclamation, String> colAction;
    @FXML private ListView<String> demandesCreationList;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        if (dateLabel != null) {
            dateLabel.setText(LocalDate.now().format(formatter));
        }

        List<Demande> demandes = chargerDemandes();
        List<Reclamation> reclamations = chargerReclamations();
        List<EtudiantHandicape> etudiants = chargerEtudiants();

        afficherStatistiques(demandes, reclamations, etudiants);

        if (colId != null) colId.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getId())));
        if (colEtudiant != null) colEtudiant.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEtudiant() != null ? cellData.getValue().getEtudiant().getNom() : "Inconnu"));
        if (colType != null) colType.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getObjet()));
        if (colDate != null) colDate.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getDateCreation())));
        if (colStatut != null) colStatut.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatut().name()));
        if (colAction != null) colAction.setCellValueFactory(cellData -> new SimpleStringProperty("Voir"));

        ObservableList<Reclamation> recData = FXCollections.observableArrayList(reclamations);
        if (reclamationsTable != null) {
            reclamationsTable.setItems(recData);
        }

        if (demandesCreationList != null) {
            demandesCreationList.setItems(FXCollections.observableArrayList(new NotificationDAO().listerDemandesCreationCompteAdmin()));
        }
    }

    private List<Demande> chargerDemandes() {
        try {
            return new DemandeDAO().listerDemandes();
        } catch (RuntimeException e) {
            return FXCollections.observableArrayList();
        }
    }

    private List<Reclamation> chargerReclamations() {
        try {
            return new ReclamationDAO().listerReclamations();
        } catch (RuntimeException e) {
            return FXCollections.observableArrayList();
        }
    }

    private List<EtudiantHandicape> chargerEtudiants() {
        try {
            return new EtudiantDAO().listerEtudiants();
        } catch (RuntimeException e) {
            return FXCollections.observableArrayList();
        }
    }

    private void afficherStatistiques(List<Demande> demandes, List<Reclamation> reclamations, List<EtudiantHandicape> etudiants) {
        int total = demandes.size() + reclamations.size();
        int enAttente = 0;
        int traitees = 0;
        int rejetees = 0;

        for (Demande demande : demandes) {
            if (demande.getStatut() == StatutDemande.EN_ATTENTE || demande.getStatut() == StatutDemande.EN_COURS) {
                enAttente++;
            } else if (demande.getStatut() == StatutDemande.TRAITEE) {
                traitees++;
            } else if (demande.getStatut() == StatutDemande.REJETEE) {
                rejetees++;
            }
        }

        for (Reclamation reclamation : reclamations) {
            if (reclamation.getStatut() == StatutReclamation.NOUVELLE || reclamation.getStatut() == StatutReclamation.EN_COURS_TRAITEMENT) {
                enAttente++;
            } else if (reclamation.getStatut() == StatutReclamation.RESOLUE || reclamation.getStatut() == StatutReclamation.FERMEE) {
                traitees++;
            }
        }

        if (totalLabel != null) totalLabel.setText(String.valueOf(total));
        if (enAttenteLabel != null) enAttenteLabel.setText(String.valueOf(enAttente));
        if (traiteeLabel != null) traiteeLabel.setText(String.valueOf(traitees));
        if (rejeteeLabel != null) rejeteeLabel.setText(String.valueOf(rejetees));
        if (etudiantLabel != null) etudiantLabel.setText(String.valueOf(etudiants.size()));
    }
}
