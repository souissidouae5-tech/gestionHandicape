package uir.ac.gestionhandicape.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import uir.ac.gestionhandicape.dao.DemandeDAO;
import uir.ac.gestionhandicape.model.Demande;

public class EtudDemandesController extends BaseController implements Initializable {

    @FXML private TableView<Demande> demandesTable;
    @FXML private TableColumn<Demande, String> colRef;
    @FXML private TableColumn<Demande, String> colType;
    @FXML private TableColumn<Demande, String> colDescription;
    @FXML private TableColumn<Demande, String> colDate;
    @FXML private TableColumn<Demande, String> colStatut;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colRef.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getId())));
        colType.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getType().name()));
        colDescription.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getDescription()));
        colDate.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getDateCreation())));
        colStatut.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatut().name()));

        try {
            ObservableList<Demande> data = FXCollections.observableArrayList(new DemandeDAO().listerDemandesParEtudiant(AppSession.getIdCompte()));
            demandesTable.setItems(data);
        } catch (RuntimeException e) {
            demandesTable.setItems(FXCollections.observableArrayList());
        }
    }
}
