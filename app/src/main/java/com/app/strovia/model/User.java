package com.app.strovia.model;   // keep what Android Studio generated

import com.google.firebase.firestore.ServerTimestamp;

import java.util.Date;

public class User {

    private String name;
    private String email;
    private String photoUrl;
    private String role;

    // Firestore fills this with the server's time when we save
    @ServerTimestamp
    private Date createdAt;

    // Firestore needs an EMPTY constructor. Never delete it.
    public User() {
    }

    public User(String name, String email) {
        this.name = name;
        this.email = email;
        this.photoUrl = "";
        this.role = "user";
    }

    // Firestore reads and writes the fields through these getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}