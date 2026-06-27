package com.kasirapotek.service;

import com.kasirapotek.dao.DatabaseHelper;
import com.kasirapotek.dao.UserDao;
import com.kasirapotek.model.User;

public class AuthService {

    private static AuthService instance;
    private User currentUser;

    private AuthService() {
    }

    public static AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {
            return null;
        }

        String hashedPassword = DatabaseHelper.hashPassword(password);
        UserDao userDao = new UserDao();
        User user = userDao.findByUsername(username.trim());

        if (user != null && user.getPassword().equals(hashedPassword)) {
            currentUser = user;
            return currentUser;
        }

        return null;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isAdmin() {
        return currentUser != null && "ADMIN".equals(currentUser.getRole());
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
