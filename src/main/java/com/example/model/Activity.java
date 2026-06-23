package com.example.model;

import java.util.concurrent.atomic.AtomicInteger;

/*
1️⃣ ACTIVITY ENTITY
2️⃣ REPRESENTS A CLUB ACTIVITY (Gym, Yoga, etc.)
*/

public class Activity {
    private static final AtomicInteger ID_GENERATOR = new AtomicInteger(500);

    private int id;
    private String name;
    private String description;
    private int capacity;
    private String schedule;

    public Activity(String name, String description, int capacity, String schedule) {
        this.id = ID_GENERATOR.incrementAndGet();
        this.name = name;
        this.description = description;
        this.capacity = capacity;
        this.schedule = schedule;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getCapacity() { return capacity; }
    public String getSchedule() { return schedule; }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setSchedule(String schedule) { this.schedule = schedule; }
}
