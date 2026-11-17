package application.model;

/** The logged-in user, as returned by the API. (Replaces parsing data/users.txt.) */
public class User {
	private String username;
	private String displayName;
	private String email;

	public User() {
	}

	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }
	public String getDisplayName() { return displayName; }
	public void setDisplayName(String displayName) { this.displayName = displayName; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
}
