package uir.ac.gestionhandicape.controllers;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import uir.ac.gestionhandicape.dao.NotificationDAO;

public class SignUpController extends BaseController implements Initializable {

	@FXML private TextField nomField;
	@FXML private TextField prenomField;
	@FXML private ComboBox<String> handicapBox;

	@Override
	public void initialize(URL url, ResourceBundle rb) {
	}

	@FXML
	private void handleRegister(ActionEvent event) {
		String nom = nomField.getText().trim();
		String prenom = prenomField.getText().trim();
		String handicap = handicapBox.getValue();

		if (nom.isEmpty() || prenom.isEmpty() || handicap == null) {
			afficherAttention("Demande incomplète", "Veuillez saisir le nom, le prénom et le type de handicap.");
			return;
		}

		boolean envoyee =
				new NotificationDAO().notifierAdminsCreationCompte(nom, prenom, handicap);

		if (!envoyee) {
			afficherErreur("Demande non envoyée", "Aucun administrateur actif n'a été trouvé ou la base de données est indisponible.");
			return;
		}

		afficherSucces("Demande envoyée", "Votre demande a été envoyée à l'administrateur. Il créera votre compte après vérification.");
		ouvrirVue(event, "Login.fxml");
	}

	@FXML
	private void handleAideAdmin(MouseEvent event) {
		afficherInfo("Création de compte", "Remplissez le nom, le prénom et le type de handicap. La demande sera envoyée à l'administrateur.");
	}

	@FXML
	private void handleGoToLogin(MouseEvent event) {
		ouvrirVue(event, "Login.fxml");
	}
}
