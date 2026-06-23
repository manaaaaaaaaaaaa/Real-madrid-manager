package com.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.example.model.User;
import com.example.util.DatabaseConnection;

/*
1️⃣ DATA ACCESS LAYER (SQL VERSION)
2️⃣ CONNECTS SERVICE TO MYSQL DATABASE
*/

public class UserDAO {

    public User findUser(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<User> getMembers() {
        return getAllUsers();
    }

    public int getTotalMembers() {
        return getAllUsers().size();
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role = 'MEMBER'";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public void addMember(User user) throws SQLException {
    String sql = "INSERT INTO users (username, password, role, email, phone, address, nom, prenom, dob, weight, first_login) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setString(1, user.getUsername());
        stmt.setString(2, user.getPassword());
        stmt.setString(3, user.getRole());
        stmt.setString(4, user.getEmail());
        stmt.setString(5, user.getPhone());
        stmt.setString(6, user.getAddress());
        stmt.setString(7, user.getNom());
        if (user.getDateOfBirth() == null || user.getDateOfBirth().trim().isEmpty()) {
        stmt.setNull(8, java.sql.Types.DATE);
         } else {
         stmt.setString(8, user.getDateOfBirth());
         }
        // If date is empty, save NULL instead of empty string
        if (user.getDateOfBirth() == null || user.getDateOfBirth().trim().isEmpty()) {
        stmt.setNull(9, java.sql.Types.DATE);
        } else {
    stmt.setString(9, user.getDateOfBirth()); // Save date as string, handle parsing in service if needed
        }
        stmt.setDouble(10, user.getWeight());
        stmt.setBoolean(11, true);
        
        int rows = stmt.executeUpdate();
        System.out.println("✅ Member inserted! Rows affected: " + rows);
        
    } catch (SQLException e) {
        System.err.println("❌ SQL Error: " + e.getMessage());
        throw e; // throw so the view can catch it
    }
}

    public void updateMember(User user) {
        String sql = "UPDATE users SET username=?, password=?, email=?, phone=?, address=?, nom=?, prenom=?, dob=?, weight=?, first_login=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getPhone());
            stmt.setString(5, user.getAddress());
            stmt.setString(6, user.getNom());
            stmt.setString(7, user.getPrenom());
            stmt.setString(8, user.getDateOfBirth());
            stmt.setDouble(9, user.getWeight());
            stmt.setBoolean(10, user.isFirstLogin());
            stmt.setInt(11, user.getId());
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteMember(int id) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User(
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("role"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("address"),
            rs.getString("nom"),
            rs.getString("prenom"),
            rs.getString("dob"),
            rs.getDouble("weight")
        );
        // Set id manually since constructor generates a new one
        try {
            java.lang.reflect.Field idField = User.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(user, rs.getInt("id"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        user.setFirstLogin(rs.getBoolean("first_login"));
        user.setStatus(rs.getString("status"));
        return user;
    }
    
    public void updatePassword(int userId, String newPassword) {
    String sql = "UPDATE users SET password = ?, first_login = false WHERE id = ?";
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setString(1, newPassword);
        stmt.setInt(2, userId);
        
        int rows = stmt.executeUpdate();
        System.out.println("✅ Password updated! Rows affected: " + rows);
        
    } catch (SQLException e) {
        System.err.println("❌ Password update failed: " + e.getMessage());
        e.printStackTrace();
    }
}

    public void updateFirstLogin(int userId, boolean value) {
        String sql = "UPDATE users SET first_login = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBoolean(1, value);
            stmt.setInt(2, userId);
            
            int rows = stmt.executeUpdate();
            System.out.println("✅ First login updated! Rows affected: " + rows);
            
        } catch (SQLException e) {
            System.err.println("❌ First login update failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
