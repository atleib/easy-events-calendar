package application.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import application.Alerts;
import application.Navigator;
import application.api.ApiClient;
import application.api.ApiException;
import application.api.Session;
import application.model.Event;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/** Month view. Events for the visible 6-week range are fetched from the API. */
public class CalendarPageController {
	@FXML private Button nextMonth;
	@FXML private Button addEvent;
	@FXML private TextArea dayListing;
	@FXML private Button previousMonth;
	@FXML private Button deleteEvent;
	@FXML private Button loggingOut;
	@FXML private Label monthLabel;
	@FXML private Label welcomeLabel;
	@FXML private Button allEvents;
	@FXML private Label curDay;
	@FXML private GridPane gridpane;

	private final List<Button> gridButtons = new ArrayList<>();
	private List<Event> events = new ArrayList<>();
	private YearMonth shown = YearMonth.now();
	private Button selectedButton;

	/** Called automatically by FXMLLoader. */
	@FXML
	void initialize() {
		welcomeLabel.setText("Welcome " + Session.user().getDisplayName());
		for (int row = 0; row < 6; row++) {
			for (int col = 0; col < 7; col++) {
				Button b = new Button();
				b.setPrefSize(100, 100);
				b.setPadding(new Insets(10));
				b.setTextAlignment(TextAlignment.RIGHT);
				b.setFont(Font.font("Roboto", 16));
				b.setOnAction(e -> selectDay(b));
				gridpane.add(b, col, row);
				gridButtons.add(b);
			}
		}
		populate();
	}

	@FXML
	void changeMonth(ActionEvent event) {
		shown = event.getSource() == previousMonth ? shown.minusMonths(1) : shown.plusMonths(1);
		populate();
	}

	private void populate() {
		monthLabel.setText(shown.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault()) + ", " + shown.getYear());
		LocalDate start = shown.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
		LocalDate end = start.plusDays(gridButtons.size() - 1);
		try {
			events = ApiClient.get().events(start, end);
		} catch (ApiException e) {
			events = new ArrayList<>();
			Alerts.error(e.getMessage());
		}

		LocalDate day = start;
		for (Button b : gridButtons) {
			String iso = day.toString();
			boolean inMonth = YearMonth.from(day).equals(shown);
			long count = events.stream().filter(e -> iso.equals(e.getDate())).count();
			b.setId(iso);
			b.setText(day.getDayOfMonth() + (count > 0 ? "\n*" : ""));
			b.setTextFill(inMonth ? Color.BLACK : Color.GRAY);
			b.setDisable(!inMonth);
			b.getStyleClass().remove("selectedDate");
			day = day.plusDays(1);
		}
		dayListing.setText("");
		curDay.setText("");
		selectedButton = null;
	}

	private void selectDay(Button b) {
		if (selectedButton != null) selectedButton.getStyleClass().remove("selectedDate");
		selectedButton = b;
		b.getStyleClass().add("selectedDate");
		curDay.setText("Here are your events for the " + b.getId() + ":");
		StringBuilder sb = new StringBuilder();
		for (Event e : events) {
			if (b.getId().equals(e.getDate())) sb.append(e);
		}
		dayListing.setText(sb.length() == 0 ? "There are no events on " + b.getId() : sb.toString());
	}

	@FXML
	void LogOut(ActionEvent event) {
		if (Alerts.confirm("Logging out", "You are about to log out!", "Are you sure you want to log out?")) {
			Session.clear();
			Navigator.go(loggingOut, "WelcomePage.fxml");
		}
	}

	@FXML
	void changeWeekView(ActionEvent event) {
		Navigator.go(allEvents, "AllEvents.fxml");
	}

	@FXML
	void ChangeDeleteEvent(ActionEvent event) {
		Navigator.go(deleteEvent, "DeleteEvent.fxml");
	}

	@FXML
	void ChangeAddEvent(ActionEvent event) {
		AddEventController c = Navigator.go(addEvent, "AddEvent.fxml");
		if (selectedButton != null) c.presetDate(LocalDate.parse(selectedButton.getId()));
	}
}
