package application.controller;

import application.Alerts;
import application.Navigator;
import application.api.ApiClient;
import application.api.ApiException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

/** Sign-up screen. Creates the account through the API and logs straight in. */
public class NewUserController {
	@FXML private Button confirm;
	@FXML private TextField password;
	@FXML private TextField confirmPassword;
	@FXML private Button back;
	@FXML private TextField email;
	@FXML private TextField individual;
	@FXML private TextField username;

	@FXML
	void initialize() {
		username.setPromptText("Username");
		password.setPromptText("Password (8+ characters)");
	}

	@FXML
	void CreateUser(ActionEvent event) {
		String userName = username.getText().trim();
		String pass = password.getText();
		String fullEmail = email.getText().trim();
		String person = individual.getText().trim();
		String confirmation = confirmPassword.getText();

		if (userName.isEmpty() || pass.isEmpty() || fullEmail.isEmpty() || person.isEmpty() || confirmation.isEmpty()) {
			Alerts.error("Please fill out everything");
			return;
		}
		if (!confirmation.equals(pass)) {
			Alerts.error("Passwords do not match");
			return;
		}
		try {
			ApiClient.get().register(userName, pass, person, fullEmail);
			Navigator.go(confirm, "CalendarPage.fxml");
		} catch (ApiException e) {
			Alerts.error(e.getMessage());
		}
	}

	@FXML
	void BackScreen(ActionEvent event) {
		Navigator.go(back, "WelcomePage.fxml");
	}
}
