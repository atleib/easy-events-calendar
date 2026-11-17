package application.controller;

import application.Alerts;
import application.Navigator;
import application.api.ApiClient;
import application.api.ApiException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Login screen. Credentials are now checked by the API instead of data/users.txt. */
public class WelcomePageController {
	@FXML private Button newuser;
	@FXML private PasswordField password;
	@FXML private Button loggingIn;
	@FXML private TextField username;
	@FXML private Label invalid;

	@FXML
	void CreateUser(ActionEvent event) {
		Navigator.go(newuser, "NewUser.fxml");
	}

	@FXML
	void LogIn(ActionEvent event) {
		String userName = username.getText().trim();
		String pass = password.getText();
		if (userName.isEmpty() && pass.isEmpty()) {
			Alerts.error("Please enter a username and password");
			return;
		} else if (pass.isEmpty()) {
			Alerts.error("Please enter a password");
			return;
		} else if (userName.isEmpty()) {
			Alerts.error("Please enter a username");
			return;
		}
		try {
			ApiClient.get().login(userName, pass);
			Navigator.go(loggingIn, "CalendarPage.fxml");
		} catch (ApiException e) {
			invalid.setStyle("-fx-text-fill: red");
			invalid.setText(e.getMessage());
		}
	}
}
