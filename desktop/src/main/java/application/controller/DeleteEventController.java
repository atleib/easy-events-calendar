package application.controller;

import application.Alerts;
import application.Navigator;
import application.api.ApiClient;
import application.api.ApiException;
import application.model.Event;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;

public class DeleteEventController {
	@FXML private Button cancel;
	@FXML private ChoiceBox<Event> choiceBox;
	@FXML private Button delete;

	@FXML
	void initialize() {
		try {
			choiceBox.getItems().setAll(ApiClient.get().events());
		} catch (ApiException e) {
			Alerts.error(e.getMessage());
		}
	}

	@FXML
	void BackScreen(ActionEvent event) {
		Navigator.go(cancel, "CalendarPage.fxml");
	}

	@FXML
	void deleteEvent(ActionEvent event) {
		Event selected = choiceBox.getValue();
		if (selected == null) {
			Alerts.error("Please choose an event to delete");
			return;
		}
		try {
			ApiClient.get().deleteEvent(selected.getId());
			Navigator.go(delete, "CalendarPage.fxml");
		} catch (ApiException e) {
			Alerts.error(e.getMessage());
		}
	}
}
