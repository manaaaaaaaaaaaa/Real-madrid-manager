package com.example.service;

import com.example.dao.UserDAO;
import com.example.model.User;

public class AuthService {

    private UserDAO userDAO = new UserDAO();

    // Returns role string or throws exception if login fails
    public String login(String username, String password) throws Exception {

        // VALIDATION — empty fields
        if (username == null || username.trim().isEmpty()) {
            throw new Exception("Username cannot be empty.");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new Exception("Password cannot be empty.");
        }

        // CHECK DATABASE
        User user = userDAO.findUser(username);

        if (user == null || !user.getPassword().equals(password)) {
            throw new Exception("Wrong username or password. Please try again.");
        }

        return user.getRole();
    }

    // Returns the full User object after login
    public User findUser(String username) {
        return userDAO.findUser(username);
    }
}