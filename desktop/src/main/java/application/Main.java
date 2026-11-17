package application;

import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class Main extends Application {
	@Override
	public void start(Stage primaryStage) {
		primaryStage.getIcons().add(new Image(getClass().getResourceAsStream("/appLogo.png")));
		primaryStage.setTitle("Easy Events");
		Navigator.show(primaryStage, "WelcomePage.fxml");
	}

	public static void main(String[] args) {
		launch(args);
	}
}
