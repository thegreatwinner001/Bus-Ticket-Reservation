package com.example.bus.dao;

import com.example.bus.DBConnection;
import com.example.bus.model.User;
import java.sql.*;

public class UserDAO {

    // If user exists (by email) return it, else create one
    public User createIfNotExist(String name, String email, String phone) throws SQLException {
        String find = "SELECT * FROM users WHERE email = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(find)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User u = new User();
                u.setId(rs.getInt("id"));
                u.setName(rs.getString("name"));
                u.setEmail(rs.getString("email"));
                u.setPhone(rs.getString("phone"));
                return u;
            }
        }

        String insert = "INSERT INTO users(name, email, phone) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                User u = new User();
                u.setId(keys.getInt(1));
                u.setName(name);
                u.setEmail(email);
                u.setPhone(phone);
                return u;
            }
        }
        return null;
    }
}
