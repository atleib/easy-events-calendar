package application.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * One calendar event, as returned by the API. (Replaces parsing data/events/&lt;user&gt;.txt.)
 * date is ISO "2026-11-05", time is 24h "14:30". The API already sorts by date then time.
 */
public class Event {
	private static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern("hh:mma", Locale.US);

	private Long id;
	private String date;
	private String time;
	private String description;
	private String notes;

	public Event() {
	}

	public Event(String date, String time, String description, String notes) {
		this.date = date;
		this.time = time;
		this.description = description;
		this.notes = notes;
	}

	/** Same layout as the original: day, time, description: ..., notes: ... */
	@Override
	public String toString() {
		String n = (notes == null || notes.isBlank()) ? " There are no notes for event." : notes;
		return date + ", " + displayTime() + ", description: " + description + ", notes: " + n + " \n";
	}

	public String displayTime() {
		try {
			return LocalTime.parse(time).format(DISPLAY_TIME).toLowerCase(Locale.US);
		} catch (RuntimeException e) {
			return time;
		}
	}

	public Long getId() { return id; }
	public void setId(Long id) { this.id = id; }
	public String getDate() { return date; }
	public void setDate(String date) { this.date = date; }
	public String getTime() { return time; }
	public void setTime(String time) { this.time = time; }
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	public String getNotes() { return notes; }
	public void setNotes(String notes) { this.notes = notes; }
}
