package ch.uzh.ifi.hase.soprafs24.rest.dto;

public class UserPostDTO {

    private String name;
    private String username;
    private String password; // Add password field

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() { // Corrected method
        return password;
    }

    public void setPassword(String password) { // Added setter
        this.password = password;
    }
}
