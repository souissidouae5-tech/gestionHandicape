package uir.ac.gestionhandicape.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import uir.ac.gestionhandicape.dao.CompteDAO;
import uir.ac.gestionhandicape.dao.EtudiantDAO;
import uir.ac.gestionhandicape.model.EtudiantHandicape;

public class AdminEtudiantsController extends AdminBaseController implements Initializable {

    @FXML private TableView<EtudiantHandicape> etudiantsTable;
    @FXML private TableColumn<EtudiantHandicape, String> colNumero;
    @FXML private TableColumn<EtudiantHandicape, String> colNom;
    @FXML private TableColumn<EtudiantHandicape, String> colPrenom;
    @FXML private TableColumn<EtudiantHandicape, String> colEmail;
    @FXML private TableColumn<EtudiantHandicape, String> colStatut;
    @FXML private TableColumn<EtudiantHandicape, Void> colAction;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colNumero.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCne()));
        colNom.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNom()));
        colPrenom.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getPrenom()));
        colEmail.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmail()));
        colStatut.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().isActif() ? "Actif" : "Inactif"));
        configurerColonneActions();
        chargerEtudiants();
    }

    @Override
    @FXML
    public void handleAjouter(ActionEvent event) {
        ouvrirVue(event, "AdminCreationCompte.fxml");
    }

    @Override
    @FXML
    public void handleModifier(ActionEvent event) {
        if (etudiantsTable.getSelectionModel().getSelectedItem() == null) {
            afficherAttention("Selection requise", "Veuillez selectionner un etudiant a modifier.");
            return;
        }
        AdminModifierEtudiantController.setEtudiantSelectionne(etudiantsTable.getSelectionModel().getSelectedItem());
        ouvrirVue(event, "AdminModifierEtudiant.fxml");
    }

    @Override
    @FXML
    public void handleSupprimer(ActionEvent event) {
        if (etudiantsTable.getSelectionModel().getSelectedItem() == null) {
            afficherAttention("Selection requise", "Veuillez selectionner un etudiant a supprimer.");
            return;
        }

        supprimerEtudiant(etudiantsTable.getSelectionModel().getSelectedItem());
    }

    private void configurerColonneActions() {
        colAction.setCellFactory(column -> new TableCell<EtudiantHandicape, Void>() {
            private final Button modifierButton = new Button("Modifier");
            private final Button supprimerButton = new Button("Supprimer");
            private final HBox actions = new HBox(8.0, modifierButton, supprimerButton);

            {
                actions.setAlignment(Pos.CENTER);
                modifierButton.setMinWidth(74.0);
                supprimerButton.setMinWidth(84.0);
                modifierButton.setStyle("-fx-background-color:#073566;-fx-text-fill:#ffffff;-fx-font-weight:bold;-fx-cursor:hand;");
                supprimerButton.setStyle("-fx-background-color:#ffffff;-fx-text-fill:#073566;-fx-font-weight:bold;-fx-border-color:#073566;-fx-cursor:hand;");

                modifierButton.setOnAction(event -> {
                    EtudiantHandicape etudiant = getEtudiantCourant();
                    if (etudiant != null) {
                        AdminModifierEtudiantController.setEtudiantSelectionne(etudiant);
                        ouvrirVue(event, "AdminModifierEtudiant.fxml");
                    }
                });

                supprimerButton.setOnAction(event -> {
                    EtudiantHandicape etudiant = getEtudiantCourant();
                    if (etudiant != null) {
                        supprimerEtudiant(etudiant);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actions);
            }

            private EtudiantHandicape getEtudiantCourant() {
                int index = getIndex();
                if (index < 0 || index >= getTableView().getItems().size()) {
                    return null;
                }
                return getTableView().getItems().get(index);
            }
        });
    }

    private void supprimerEtudiant(EtudiantHandicape etudiant) {
        if (confirmer("Suppression etudiant", "Confirmer la suppression de l'etudiant selectionne ?")) {
            if (etudiant.getCne() == null || etudiant.getCne().trim().isEmpty()) {
                boolean compteSupprime = new CompteDAO().supprimerCompte(etudiant.getIdCompte());
                if (compteSupprime) {
                    afficherSucces("Compte supprime", "Le compte etudiant incomplet a ete supprime.");
                    chargerEtudiants();
                } else {
                    afficherErreur("Erreur", "Le compte etudiant incomplet n'a pas pu etre supprime.");
                }
                return;
            }

            boolean supprimEtudiant = new EtudiantDAO().supprimerEtudiant(etudiant.getIdCompte());
            boolean compteInactif = new CompteDAO().modifierActif(etudiant.getIdCompte(), false);

            if (supprimEtudiant || compteInactif) {
                afficherSucces("Etudiant supprime", "L'etudiant selectionne a ete mis a jour dans la base de donnees.");
                chargerEtudiants();
            } else {
                afficherErreur("Erreur", "La suppression n'a pas pu etre effectuee.");
            }
        }
    }

    private void chargerEtudiants() {
        try {
            ObservableList<EtudiantHandicape> data = FXCollections.observableArrayList(new EtudiantDAO().listerEtudiants());
            etudiantsTable.setItems(data);
        } catch (RuntimeException e) {
            etudiantsTable.setItems(FXCollections.observableArrayList());
        }
    }
}
