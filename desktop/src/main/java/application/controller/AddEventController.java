package application.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

import application.Alerts;
import application.Navigator;
import application.api.ApiClient;
import application.api.ApiException;
import application.model.Event;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class AddEventController {
	@FXML private DatePicker date;
	@FXML private Button cancel;
	@FXML private Button add;
	@FXML private TextArea notes;
	@FXML private TextArea description;
	@FXML private TextField time;

	/** Accepts the old "02:30pm" style as well as "2:30 pm" and 24h "14:30". */
	private static final List<DateTimeFormatter> TIME_FORMATS = List.of(
			fmt("hh:mma"), fmt("h:mma"), fmt("hh:mm a"), fmt("h:mm a"), fmt("HH:mm"), fmt("H:mm"));

	private static DateTimeFormatter fmt(String pattern) {
		return new DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern(pattern).toFormatter(Locale.US);
	}

	void presetDate(LocalDate day) {
		date.setValue(day);
	}

	@FXML
	void CancelEvent(ActionEvent event) {
		Navigator.go(cancel, "CalendarPage.fxml");
	}

	@FXML
	void AddConfirmation(ActionEvent event) {
		LocalDate day = date.getValue();
		String timeText = time.getText().trim();
		String desc = description.getText().trim();
		String note = notes.getText().trim();
		if (day == null || timeText.isEmpty() || desc.isEmpty()) {
			Alerts.error("Please fill out everything");
			return;
		}
		LocalTime parsed = parseTime(timeText);
		if (parsed == null) {
			Alerts.error("Please enter a correct time.");
			return;
		}
		try {
			String hhmm = parsed.format(DateTimeFormatter.ofPattern("HH:mm"));
			ApiClient.get().createEvent(new Event(day.toString(), hhmm, desc, note.isEmpty() ? null : note));
			Navigator.go(add, "CalendarPage.fxml");
		} catch (ApiException e) {
			Alerts.error(e.getMessage());
		}
	}

	private static LocalTime parseTime(String text) {
		for (DateTimeFormatter f : TIME_FORMATS) {
			try {
				return LocalTime.parse(text, f);
			} catch (DateTimeParseException ignored) {
				// try next format
			}
		}
		return null;
	}
}
