package uir.ac.gestionhandicape.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import uir.ac.gestionhandicape.dao.ArchiveDAO;
import uir.ac.gestionhandicape.dao.DemandeDAO;
import uir.ac.gestionhandicape.dao.ReclamationDAO;
import uir.ac.gestionhandicape.model.Demande;
import uir.ac.gestionhandicape.model.Reclamation;

public class ArchivageController extends AdminBaseController implements Initializable {

    @FXML private TableView<ElementArchivage> archivesTable;
    @FXML private TableColumn<ElementArchivage, String> colId;
    @FXML private TableColumn<ElementArchivage, String> colType;
    @FXML private TableColumn<ElementArchivage, String> colElement;
    @FXML private TableColumn<ElementArchivage, String> colDate;
    @FXML private TableColumn<ElementArchivage, String> colMotif;
    @FXML private TableColumn<ElementArchivage, String> colActions;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getId())));
        colType.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getType()));
        colElement.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getElement()));
        colDate.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDate()));
        colMotif.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getMotif()));
        colActions.setCellValueFactory(cellData -> new SimpleStringProperty("Archiver"));

        chargerElements();

        archivesTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1 && archivesTable.getSelectionModel().getSelectedItem() != null) {
                afficherDetailsElement(archivesTable.getSelectionModel().getSelectedItem());
            }
        });
    }

    @FXML
    public void handleArchiver(ActionEvent event) {
        ElementArchivage element = archivesTable.getSelectionModel().getSelectedItem();
        if (element == null) {
            afficherAttention("Sélection requise", "Veuillez sélectionner une demande ou une réclamation à archiver.");
            return;
        }

        if (!confirmer("Archivage", "Archiver l'élément sélectionné ?")) {
            return;
        }

        boolean archive = new ArchiveDAO().ajouterArchive(
                element.getType(),
                element.getId(),
                element.getContenuJson(),
                1,
                element.getMotif()
        );

        if (archive) {
            archivesTable.getItems().remove(element);
            afficherSucces("Archivage", "L'élément sélectionné a été archivé.");
        } else {
            afficherErreur("Archivage", "L'élément n'a pas pu être archivé.");
        }
    }

    private void chargerElements() {
        ObservableList<ElementArchivage> data = FXCollections.observableArrayList();

        try {
            for (Demande demande : new DemandeDAO().listerDemandes()) {
                data.add(ElementArchivage.depuisDemande(demande));
            }

            for (Reclamation reclamation : new ReclamationDAO().listerReclamations()) {
                data.add(ElementArchivage.depuisReclamation(reclamation));
            }
        } catch (RuntimeException e) {
            data.clear();
        }

        archivesTable.setItems(data);
    }

    private void afficherDetailsElement(ElementArchivage element) {
        afficherInfo("Détails",
                "Référence : " + element.getType() + "-" + element.getId() + "\n" +
                "Type : " + element.getType() + "\n" +
                "Élément : " + element.getElement() + "\n" +
                "Date : " + element.getDate() + "\n" +
                "Statut / motif : " + element.getMotif()
        );
    }

    public static class ElementArchivage {
        private final int id;
        private final String type;
        private final String element;
        private final String date;
        private final String motif;
        private final String contenuJson;

        public ElementArchivage(int id, String type, String element, String date, String motif, String contenuJson) {
            this.id = id;
            this.type = type;
            this.element = element;
            this.date = date;
            this.motif = motif;
            this.contenuJson = contenuJson;
        }

        public static ElementArchivage depuisDemande(Demande demande) {
            String contenu =
                    "{\"type\":\"DEMANDE\",\"id\":" + demande.getId() +
                            ",\"titre\":\"" + nettoyer(demande.getTitre()) +
                            "\",\"description\":\"" + nettoyer(demande.getDescription()) + "\"}";

            return new ElementArchivage(
                    demande.getId(),
                    "DEMANDE",
                    demande.getTitre(),
                    String.valueOf(demande.getDateCreation()),
                    String.valueOf(demande.getStatut()),
                    contenu
            );
        }

        public static ElementArchivage depuisReclamation(Reclamation reclamation) {
            String contenu =
                    "{\"type\":\"RECLAMATION\",\"id\":" + reclamation.getId() +
                            ",\"objet\":\"" + nettoyer(reclamation.getObjet()) +
                            "\",\"contenu\":\"" + nettoyer(reclamation.getContenu()) + "\"}";

            return new ElementArchivage(
                    reclamation.getId(),
                    "RECLAMATION",
                    reclamation.getObjet(),
                    String.valueOf(reclamation.getDateCreation()),
                    String.valueOf(reclamation.getStatut()),
                    contenu
            );
        }

        private static String nettoyer(String valeur) {
            if (valeur == null) {
                return "";
            }
            return valeur.replace("\\", "\\\\").replace("\"", "\\\"");
        }

        public int getId() {
            return id;
        }

        public String getType() {
            return type;
        }

        public String getElement() {
            return element;
        }

        public String getDate() {
            return date;
        }

        public String getMotif() {
            return motif;
        }

        public String getContenuJson() {
            return contenuJson;
        }
    }
}
