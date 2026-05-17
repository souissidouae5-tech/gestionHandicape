package uir.ac.gestionhandicape.controllers;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.TableView;
import uir.ac.gestionhandicape.dao.DemandeDAO;
import uir.ac.gestionhandicape.dao.ReclamationDAO;
import uir.ac.gestionhandicape.model.Demande;
import uir.ac.gestionhandicape.model.Reclamation;
import uir.ac.gestionhandicape.model.StatutDemande;
import uir.ac.gestionhandicape.model.StatutReclamation;

public class StatistiquesController extends AdminBaseController implements Initializable {
    
    @FXML private PieChart pieStatuts;
    @FXML private BarChart<String, Number> barAnnuel;
    @FXML private TableView<String> statsTable;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        List<Demande> demandes = chargerDemandes();
        List<Reclamation> reclamations = chargerReclamations();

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

        if (pieStatuts != null) {
            pieStatuts.getData().addAll(
                new PieChart.Data("En attente", enAttente),
                new PieChart.Data("Traitées", traitees),
                new PieChart.Data("Rejetées", rejetees)
            );
        }

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Dossiers");
        series.getData().add(new XYChart.Data<>("Demandes", demandes.size()));
        series.getData().add(new XYChart.Data<>("Réclamations", reclamations.size()));
        if (barAnnuel != null) {
            barAnnuel.getData().add(series);
        }
    }

    private List<Demande> chargerDemandes() {
        try {
            return new DemandeDAO().listerDemandes();
        } catch (RuntimeException e) {
            return java.util.Collections.emptyList();
        }
    }

    private List<Reclamation> chargerReclamations() {
        try {
            return new ReclamationDAO().listerReclamations();
        } catch (RuntimeException e) {
            return java.util.Collections.emptyList();
        }
    }
}
