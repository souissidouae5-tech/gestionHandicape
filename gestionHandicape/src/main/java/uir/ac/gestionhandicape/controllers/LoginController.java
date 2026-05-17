package uir.ac.gestionhandicape.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import javafx.scene.input.MouseEvent;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        if (errorLabel != null) {
            errorLabel.setVisible(false);
        }
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String email = emailField.getText().trim();
        String password = passwordField.getText().trim();

        if (email.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs.");
            showAlert(Alert.AlertType.WARNING, "Champs obligatoires", "Veuillez saisir votre adresse e-mail et votre mot de passe.");
            return;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            showError("Adresse e-mail invalide.");
            showAlert(Alert.AlertType.WARNING, "Adresse e-mail invalide", "Veuillez saisir une adresse e-mail correcte.");
            return;
        }

        if (authenticate(email, password)) {
            uir.ac.gestionhandicape.dao.CompteDAO compteDAO = new uir.ac.gestionhandicape.dao.CompteDAO();
            int idCompte = compteDAO.trouverIdParLogin(email);
            String role = compteDAO.trouverRoleParLogin(email);
            AppSession.ouvrir(idCompte, email, role);

            showAlert(Alert.AlertType.INFORMATION, "Connexion réussie", "Bienvenue sur la plateforme Gestion Handicap.");
            navigateWithAction(event, AppSession.isAdmin() ? "/vue/AdmiDash.fxml" : "/vue/EtudDash.fxml");
        } else {
            showError("Email ou mot de passe incorrect.");
            showAlert(Alert.AlertType.ERROR, "Connexion refusée", "Email ou mot de passe incorrect.");
        }
    }

    @FXML
    private void handleGoToRegister(MouseEvent event) {
        navigateWithMouse(event, "/vue/SignUp.fxml");
    }

    private boolean authenticate(String email, String password) {
        uir.ac.gestionhandicape.service.CompteService compteService = new uir.ac.gestionhandicape.service.CompteService();
        return compteService.connecter(email, password);
    }

    private void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setText(message);
            errorLabel.setVisible(true);
        }
    }

    private void navigateWithAction(ActionEvent event, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur de navigation : " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Erreur de navigation", "Impossible d'ouvrir la page demandée.");
        }
    }

    private void navigateWithMouse(MouseEvent event, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur de navigation : " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Erreur de navigation", "Impossible d'ouvrir la page demandée.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
