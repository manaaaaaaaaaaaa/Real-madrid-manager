package com.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.example.model.Registration;
import com.example.util.DatabaseConnection;

/*
1️⃣ DATA ACCESS LAYER (SQL VERSION)
2️⃣ CONNECTS SERVICE TO MYSQL DATABASE
*/

public class RegistrationDAO {

    public List<Registration> getAllRegistrations() {
        List<Registration> registrations = new ArrayList<>();
        String sql = "SELECT * FROM registrations";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                registrations.add(mapResultSetToRegistration(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return registrations;
    }

    public int getTotalRegistrations() {
        return getAllRegistrations().size();
    }

    public int getPendingRegistrationsCount() {
        return (int) getAllRegistrations().stream()
                .filter(r -> "PENDING".equals(r.getStatus()))
                .count();
    }

    public void addRegistration(Registration registration) {
        String sql = "INSERT INTO registrations (user_id, activity_id, status) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, registration.getUserId());
            stmt.setInt(2, registration.getActivityId());
            stmt.setString(3, registration.getStatus());
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateStatus(int id, String status) {
        String sql = "UPDATE registrations SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, id);
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteRegistration(int id) {
        String sql = "DELETE FROM registrations WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Registration> getByUserId(int userId) {
        List<Registration> registrations = new ArrayList<>();
        String sql = "SELECT * FROM registrations WHERE user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                registrations.add(mapResultSetToRegistration(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return registrations;
    }

    public void cancel(int userId, int activityId) {
        String sql = "DELETE FROM registrations WHERE user_id = ? AND activity_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, activityId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Registration mapResultSetToRegistration(ResultSet rs) throws SQLException {
        Registration reg = new Registration(
            rs.getInt("user_id"),
            rs.getInt("activity_id")
        );
        // Set id manually
        try {
            java.lang.reflect.Field idField = Registration.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(reg, rs.getInt("id"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        reg.setStatus(rs.getString("status"));
        return reg;
    }

}
