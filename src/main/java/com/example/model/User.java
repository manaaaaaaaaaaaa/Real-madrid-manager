package com.example.model;

import java.util.concurrent.atomic.AtomicInteger;

/*
1️⃣ USER ENTITY (DATA ONLY)
2️⃣ REPRESENTS A SYSTEM USER (ADMIN / MEMBER)
*/

public class User {
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(100);

    private int id;
    private String username;
    private String password;
    private String role;
    
    // Detailed info
    private String email;
    private String phone;
    private String address;
    private String status = "ACTIVE";
    private String nom;
    private String prenom;
    private String dateOfBirth;
    private double weight;
    private boolean firstLogin = true;

    // Basic Constructor
    public User(String username, String password, String role) {
        this.id = ID_GENERATOR.incrementAndGet();
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Full Constructor
    public User(String username, String password, String role, String email, String phone, String address, String nom, String prenom, String dateOfBirth, double weight) {
        this(username, password, role);
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.nom = nom;
        this.prenom = prenom;
        this.dateOfBirth = dateOfBirth;
        this.weight = weight;
    }

    // Getters
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getStatus() { return status; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getDateOfBirth() { return dateOfBirth; }
    public double getWeight() { return weight; }
    public boolean isFirstLogin() { return firstLogin; }

    // Setters
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setStatus(String status) { this.status = status; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setDateOfBirth(String dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public void setWeight(double weight) { this.weight = weight; }
    public void setFirstLogin(boolean firstLogin) { this.firstLogin = firstLogin; }
}
