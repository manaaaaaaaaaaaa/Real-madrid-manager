package com.example.dao.mock;

import java.util.ArrayList;
import java.util.List;
import com.example.model.User;
import com.example.model.Activity;
import com.example.model.Registration;

/*
1️⃣ FAKE DATABASE (IN MEMORY ONLY)
2️⃣ USED BEFORE REAL DATABASE
*/

public class FakeDatabase {

    public static List<User> users = new ArrayList<>();
    public static List<Activity> activities = new ArrayList<>();
    public static List<Registration> registrations = new ArrayList<>();

    static {
        // ADMIN
        users.add(new User("admin", "1234", "ADMIN", "admin@realmadrid.com", "+34 911", "Bernabéu, Madrid", "Zidane", "Zinedine", "1972-06-23", 80.0));

        // MEMBERS
        users.add(new User("bellingham", "1111", "MEMBER", "jude@madrid.com", "+34 555 001", "Madrid Center", "Bellingham", "Jude", "2003-06-29", 75.0));
        users.add(new User("vinicius", "2222", "MEMBER", "vini@madrid.com", "+34 555 002", "Valdebebas", "Junior", "Vinicius", "2000-07-12", 73.0));
        users.add(new User("mbappe", "7777", "MEMBER", "kylian@madrid.com", "+34 555 007", "La Finca", "Mbappé", "Kylian", "1998-12-20", 73.0));
        users.add(new User("modric", "1010", "MEMBER", "luka@madrid.com", "+34 555 010", "Madrid North", "Modric", "Luka", "1985-09-09", 66.0));

        // ACTIVITIES
        activities.add(new Activity("Yoga", "Relaxation session", 20, "18:00-19:00"));
        activities.add(new Activity("Gym", "Strength training", 15, "16:00-18:00"));
        activities.add(new Activity("Swimming", "Pool training", 10, "10:00-12:00"));

        // SAMPLE REGISTRATIONS
        registrations.add(new Registration(users.get(1).getId(), activities.get(0).getId())); // Jude -> Yoga
        registrations.add(new Registration(users.get(2).getId(), activities.get(1).getId())); // Vini -> Gym
    }
}
