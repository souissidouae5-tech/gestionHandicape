package uir.ac.gestionhandicape.controllers;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import uir.ac.gestionhandicape.dao.DemandeDAO;
import uir.ac.gestionhandicape.dao.ReclamationDAO;
import uir.ac.gestionhandicape.model.Demande;
import uir.ac.gestionhandicape.model.Reclamation;
import uir.ac.gestionhandicape.model.StatutDemande;
import uir.ac.gestionhandicape.model.StatutReclamation;

public class EtudDashController extends BaseController implements Initializable {
    
    @FXML private Label totalSoumises;
    @FXML private Label enAttenteCount;
    @FXML private Label traiteeCount;

    @FXML private TableView<Reclamation> reclamationsTable;
    @FXML private TableColumn<Reclamation, String> colRef;
    @FXML private TableColumn<Reclamation, String> colType;
    @FXML private TableColumn<Reclamation, String> colDate;
    @FXML private TableColumn<Reclamation, String> colStatut;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (colRef != null) colRef.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getId())));
        if (colType != null) colType.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getObjet()));
        if (colDate != null) colDate.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getDateCreation())));
        if (colStatut != null) colStatut.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatut().name()));

        List<Demande> demandes = chargerDemandes();
        List<Reclamation> reclamations = chargerReclamations();

        ObservableList<Reclamation> recData = FXCollections.observableArrayList(reclamations);
        if (reclamationsTable != null) reclamationsTable.setItems(recData);

        afficherStatistiques(demandes, reclamations);
    }

    private List<Demande> chargerDemandes() {
        try {
            return new DemandeDAO().listerDemandesParEtudiant(AppSession.getIdCompte());
        } catch (RuntimeException e) {
            return FXCollections.observableArrayList();
        }
    }

    private List<Reclamation> chargerReclamations() {
        try {
            return new ReclamationDAO().listerReclamationsParCompte(AppSession.getIdCompte());
        } catch (RuntimeException e) {
            return FXCollections.observableArrayList();
        }
    }

    private void afficherStatistiques(List<Demande> demandes, List<Reclamation> reclamations) {
        int total = demandes.size() + reclamations.size();
        int enAttente = 0;
        int traitees = 0;

        for (Demande demande : demandes) {
            if (demande.getStatut() == StatutDemande.EN_ATTENTE || demande.getStatut() == StatutDemande.EN_COURS) {
                enAttente++;
            } else if (demande.getStatut() == StatutDemande.TRAITEE) {
                traitees++;
            }
        }

        for (Reclamation reclamation : reclamations) {
            if (reclamation.getStatut() == StatutReclamation.NOUVELLE || reclamation.getStatut() == StatutReclamation.EN_COURS_TRAITEMENT) {
                enAttente++;
            } else if (reclamation.getStatut() == StatutReclamation.RESOLUE || reclamation.getStatut() == StatutReclamation.FERMEE) {
                traitees++;
            }
        }

        if (totalSoumises != null) totalSoumises.setText(String.valueOf(total));
        if (enAttenteCount != null) enAttenteCount.setText(String.valueOf(enAttente));
        if (traiteeCount != null) traiteeCount.setText(String.valueOf(traitees));
    }
}
