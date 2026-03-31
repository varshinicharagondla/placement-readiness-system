package com.example.demo;

import jakarta.persistence.*;

@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;        // ✅ FIXED
    private String description;
    private String username;    // ✅ keep for user

    public Long getId() {
        return id;
    }

    public String getName() {   // ✅ FIXED
        return name;
    }

    public void setName(String name) {  // ✅ FIXED
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}