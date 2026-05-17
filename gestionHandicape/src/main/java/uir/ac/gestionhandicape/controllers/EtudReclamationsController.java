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
import uir.ac.gestionhandicape.dao.ReclamationDAO;
import uir.ac.gestionhandicape.model.Reclamation;

public class EtudReclamationsController extends BaseController implements Initializable {

    @FXML private TableView<Reclamation> reclamationsTable;
    @FXML private TableColumn<Reclamation, String> colRef;
    @FXML private TableColumn<Reclamation, String> colType;
    @FXML private TableColumn<Reclamation, String> colDescription;
    @FXML private TableColumn<Reclamation, String> colDate;
    @FXML private TableColumn<Reclamation, String> colStatut;
    @FXML private TableColumn<Reclamation, String> colActions;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colRef.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getId())));
        colType.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getObjet()));
        colDescription.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getContenu()));
        colDate.setCellValueFactory(cellData -> new SimpleStringProperty(String.valueOf(cellData.getValue().getDateCreation())));
        colStatut.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getStatut().name()));
        colActions.setCellValueFactory(cellData -> new SimpleStringProperty("Voir"));

        try {
            ObservableList<Reclamation> data = FXCollections.observableArrayList(new ReclamationDAO().listerReclamationsParCompte(AppSession.getIdCompte()));
            reclamationsTable.setItems(data);
        } catch (RuntimeException e) {
            reclamationsTable.setItems(FXCollections.observableArrayList());
        }
    }
}
