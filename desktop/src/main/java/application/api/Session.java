package application.api;

import application.model.User;

/** Holds the JWT and user after login (replaces passing User between controllers). */
public final class Session {
	private static String token;
	private static User user;

	private Session() {
	}

	public static void start(String jwt, User u) {
		token = jwt;
		user = u;
	}

	public static void clear() {
		token = null;
		user = null;
	}

	public static String token() { return token; }
	public static User user() { return user; }
}
