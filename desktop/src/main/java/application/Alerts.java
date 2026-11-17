package application;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;

public final class Alerts {
	private Alerts() {
	}

	public static void error(String message) {
		Alert a = new Alert(AlertType.ERROR);
		a.setTitle("Incorrect input");
		a.setHeaderText("Error: " + message);
		a.showAndWait();
	}

	public static boolean confirm(String title, String header, String content) {
		Alert a = new Alert(AlertType.CONFIRMATION);
		a.setTitle(title);
		a.setHeaderText(header);
		a.setContentText(content);
		return a.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
	}
}
