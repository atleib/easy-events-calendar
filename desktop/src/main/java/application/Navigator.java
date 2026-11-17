package application;

import java.io.IOException;
import java.io.UncheckedIOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Replaces the FXMLLoader/Scene/Stage boilerplate that was repeated in every controller. */
public final class Navigator {
	private Navigator() {
	}

	/** Swap the window that {@code from} lives in to another FXML screen. */
	public static <T> T go(Node from, String fxml) {
		return show((Stage) from.getScene().getWindow(), fxml);
	}

	public static <T> T show(Stage stage, String fxml) {
		try {
			FXMLLoader loader = new FXMLLoader(Navigator.class.getResource("/application/view/" + fxml));
			Parent root = loader.load();
			Scene scene = new Scene(root);
			scene.getStylesheets().add(Navigator.class.getResource("/application/application.css").toExternalForm());
			stage.setScene(scene);
			stage.show();
			return loader.getController();
		} catch (IOException e) {
			throw new UncheckedIOException("Could not load " + fxml, e);
		}
	}
}
