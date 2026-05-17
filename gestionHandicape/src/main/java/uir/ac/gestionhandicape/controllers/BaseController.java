package uir.ac.gestionhandicape.controllers;

import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

public class BaseController {

    protected void ouvrirVue(Event event, String vue) {
        if (!(event.getSource() instanceof Node)) {
            return;
        }

        try {
            Node source = (Node) event.getSource();
            Parent root = FXMLLoader.load(getClass().getResource("/vue/" + vue));
            Stage stage = (Stage) source.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            afficherErreur("Navigation impossible", "La page demandee n'a pas pu etre ouverte.");
        }
    }

    protected void afficherInfo(String titre, String message) {
        afficherAlerte(Alert.AlertType.INFORMATION, titre, message);
    }

    protected void afficherSucces(String titre, String message) {
        afficherAlerte(Alert.AlertType.INFORMATION, titre, message);
    }

    protected void afficherErreur(String titre, String message) {
        afficherAlerte(Alert.AlertType.ERROR, titre, message);
    }

    protected void afficherAttention(String titre, String message) {
        afficherAlerte(Alert.AlertType.WARNING, titre, message);
    }

    protected boolean confirmer(String titre, String message) {
        Alert alert = creerAlerte(Alert.AlertType.CONFIRMATION, titre, message);
        Optional<ButtonType> reponse = alert.showAndWait();
        return reponse.isPresent() && reponse.get() == ButtonType.OK;
    }

    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        creerAlerte(type, titre, message).showAndWait();
    }

    private Alert creerAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert;
    }

    @FXML public void handleDashboard(ActionEvent event) { ouvrirVue(event, "EtudDash.fxml"); }
    @FXML public void handleDemandes(ActionEvent event) { ouvrirVue(event, "EtudDemandes.fxml"); }
    @FXML public void handleReclamations(ActionEvent event) { ouvrirVue(event, "EtudReclamationsDash.fxml"); }
    @FXML public void handleProfil(ActionEvent event) { ouvrirVue(event, "MonProfil.fxml"); }
    @FXML public void handleNouvelleDemande(ActionEvent event) { ouvrirVue(event, "NouvelleDemande.fxml"); }
    @FXML public void handleNouvelleReclamation(ActionEvent event) { ouvrirVue(event, "NouvelleReclamation.fxml"); }
    @FXML public void handleStats(ActionEvent event) { ouvrirVue(event, "Statistiques.fxml"); }
    @FXML public void handleStatistiques(ActionEvent event) { handleStats(event); }
    @FXML public void handleArchives(ActionEvent event) { ouvrirVue(event, "Archivage.fxml"); }
    @FXML public void handleComptes(ActionEvent event) { ouvrirVue(event, "AdminCreationCompte.fxml"); }
    @FXML public void handleEtudiants(ActionEvent event) { ouvrirVue(event, "AdminEtudiants.fxml"); }
    @FXML public void handleModifierEtudiant(ActionEvent event) { ouvrirVue(event, "AdminModifierEtudiant.fxml"); }
    @FXML public void handleCreationCompte(ActionEvent event) { handleComptes(event); }
    @FXML public void handleSoumettre(ActionEvent event) { handleNouvelleDemande(event); }
    @FXML public void handleNouvelle(ActionEvent event) { handleNouvelleDemande(event); }
    @FXML public void handleOpenForm(ActionEvent event) { handleNouvelleReclamation(event); }

    @FXML
    public void handleLogout(ActionEvent event) {
        if (confirmer("Deconnexion", "Voulez-vous vraiment vous deconnecter ?")) {
            AppSession.fermer();
            ouvrirVue(event, "Login.fxml");
        }
    }

    @FXML public void handleAjouter(ActionEvent event) { afficherInfo("Ajout", "Ouverture du formulaire d'ajout."); }
    @FXML public void handleModifier(ActionEvent event) { afficherAttention("Modification", "Veuillez selectionner un element a modifier."); }
    @FXML public void handleVoir(ActionEvent event) { afficherAttention("Details", "Veuillez selectionner un element a afficher."); }
    @FXML public void handleSave(ActionEvent event) { afficherSucces("Enregistrement", "Les modifications ont ete enregistrees."); }
    @FXML public void handleSaveProfile(ActionEvent event) { afficherSucces("Profil", "Votre profil a ete mis a jour."); }
    @FXML public void handleSubmitDemande(ActionEvent event) { afficherInfo("Demande", "Veuillez completer le formulaire avant la soumission."); }
    @FXML public void handleAnnuler(ActionEvent event) { afficherInfo("Annulation", "L'operation a ete annulee."); }
    @FXML public void handleEnvoyer(ActionEvent event) { afficherInfo("Reclamation", "Veuillez completer le formulaire avant l'envoi."); }
    @FXML public void handleCreerCompte(ActionEvent event) { afficherInfo("Compte", "Veuillez completer les informations du compte."); }
    @FXML public void handleAccept(ActionEvent event) { afficherSucces("Decision", "La demande a ete acceptee."); }
    @FXML public void handleResolve(ActionEvent event) { afficherSucces("Resolution", "La reclamation a ete marquee comme resolue."); }

    @FXML
    public void handleSupprimer(ActionEvent event) {
        if (confirmer("Suppression", "Confirmer la suppression de l'element selectionne ?")) {
            afficherSucces("Suppression", "L'element selectionne a ete supprime.");
        }
    }

    @FXML
    public void handleReject(ActionEvent event) {
        if (confirmer("Refus", "Confirmer le refus de cet element ?")) {
            afficherSucces("Decision", "L'element a ete refuse.");
        }
    }
}
