package application.controller;

import java.util.List;

import application.Alerts;
import application.Navigator;
import application.api.ApiClient;
import application.api.ApiException;
import application.model.Event;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;

public class AllEventsController {
	@FXML private TextArea eventList;
	@FXML private Button deleteEvent;
	@FXML private Button create;
	@FXML private Button returnButton;

	@FXML
	void initialize() {
		try {
			List<Event> events = ApiClient.get().events(); // already sorted by date, then time
			StringBuilder sb = new StringBuilder();
			events.forEach(sb::append);
			eventList.setText(sb.length() == 0 ? "There are no events to display." : sb.toString());
		} catch (ApiException e) {
			Alerts.error(e.getMessage());
		}
	}

	@FXML
	void ReturnToCalendar(ActionEvent event) {
		Navigator.go(returnButton, "CalendarPage.fxml");
	}

	@FXML
	void CreateEventScreen(ActionEvent event) {
		Navigator.go(create, "AddEvent.fxml");
	}

	@FXML
	void DeleteEventScreen(ActionEvent event) {
		Navigator.go(deleteEvent, "DeleteEvent.fxml");
	}
}
