package application;

/**
 * Entry point for the fat jar / jpackage installer. A main class that does not
 * extend Application lets JavaFX start from the classpath.
 */
public final class Launcher {
	public static void main(String[] args) {
		Main.main(args);
	}
}
