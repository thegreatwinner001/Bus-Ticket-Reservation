package com.example.bus.dao;

import com.example.bus.DBConnection;
import java.sql.*;

public class ReservationDAO {

    // Book seats transactionally
    public boolean bookSeats(int userId, int busId, int seats) throws SQLException {
        String select = "SELECT available_seats, fare FROM buses WHERE id = ? FOR UPDATE";
        String insert = "INSERT INTO reservations(user_id, bus_id, seats_booked, amount_paid) VALUES (?, ?, ?, ?)";
        String update = "UPDATE buses SET available_seats = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(select)) {
                ps.setInt(1, busId);
                ResultSet rs = ps.executeQuery();

                if (!rs.next()) {
                    conn.rollback();
                    return false;
                }

                int available = rs.getInt("available_seats");
                double fare = rs.getDouble("fare");

                if (available < seats) {
                    conn.rollback();
                    return false;
                }

                // Insert booking
                try (PreparedStatement ins = conn.prepareStatement(insert)) {
                    ins.setInt(1, userId);
                    ins.setInt(2, busId);
                    ins.setInt(3, seats);
                    ins.setDouble(4, seats * fare);
                    ins.executeUpdate();
                }

                // Update seat count
                try (PreparedStatement upd = conn.prepareStatement(update)) {
                    upd.setInt(1, available - seats);
                    upd.setInt(2, busId);
                    upd.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
