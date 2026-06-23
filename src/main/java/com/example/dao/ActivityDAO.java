package com.example.dao;

import com.example.model.Activity;
import com.example.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/*
1️⃣ DATA ACCESS LAYER (SQL VERSION)
2️⃣ CONNECTS SERVICE TO MYSQL DATABASE
*/

public class ActivityDAO {

    public List<Activity> getAllActivities() {
        List<Activity> activities = new ArrayList<>();
        String sql = "SELECT * FROM activities";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                activities.add(mapResultSetToActivity(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return activities;
    }

    public int getTotalActivities() {
        return getAllActivities().size();
    }

    public void addActivity(Activity activity) {
        String sql = "INSERT INTO activities (name, description, capacity, schedule) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, activity.getName());
            stmt.setString(2, activity.getDescription());
            stmt.setInt(3, activity.getCapacity());
            stmt.setString(4, activity.getSchedule());
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateActivity(Activity activity) {
        String sql = "UPDATE activities SET name=?, description=?, capacity=?, schedule=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, activity.getName());
            stmt.setString(2, activity.getDescription());
            stmt.setInt(3, activity.getCapacity());
            stmt.setString(4, activity.getSchedule());
            stmt.setInt(5, activity.getId());
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteActivity(int id) {
        String sql = "DELETE FROM activities WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Activity mapResultSetToActivity(ResultSet rs) throws SQLException {
        Activity activity = new Activity(
            rs.getString("name"),
            rs.getString("description"),
            rs.getInt("capacity"),
            rs.getString("schedule")
        );
        // Set id manually
        try {
            java.lang.reflect.Field idField = Activity.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(activity, rs.getInt("id"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return activity;
    }
}
