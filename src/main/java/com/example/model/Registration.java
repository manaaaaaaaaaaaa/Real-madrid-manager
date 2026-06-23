package com.example.model;

import java.util.concurrent.atomic.AtomicInteger;

/*
1️⃣ REGISTRATION ENTITY
2️⃣ LINKS A USER TO AN ACTIVITY
*/

public class Registration {
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(1000);

    private int id;
    private int userId;
    private int activityId;
    private String status; // PENDING, ACCEPTED, REJECTED

    public Registration(int userId, int activityId) {
        this.id = ID_GENERATOR.incrementAndGet();
        this.userId = userId;
        this.activityId = activityId;
        this.status = "PENDING";
    }

    // Getters
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getActivityId() { return activityId; }
    public String getStatus() { return status; }

    // Setter
    public void setStatus(String status) { this.status = status; }
}