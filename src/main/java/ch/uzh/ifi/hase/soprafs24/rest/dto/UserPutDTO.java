package ch.uzh.ifi.hase.soprafs24.rest.dto;

import java.util.Date;

public class UserPutDTO {
    private Date birthday;
    private String name;
    private String username;
    private long id;


    public long getId() {
        return id;
    }

    // Getters and Setters
    public Date getBirthday() {      //debugged for 5 hours because it didn't save birthday
        return birthday;            // problem was that this method mustn't have signature
    }

    public void setBirthday(Date birthday) {
        this.birthday = birthday;
    }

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


}