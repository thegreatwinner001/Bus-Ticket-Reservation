package com.example.bus.dao;

import com.example.bus.DBConnection;
import com.example.bus.model.Bus;
import java.sql.*;
import java.util.*;

public class BusDAO {

    // List all buses from the table
    public List<Bus> listAllBuses() throws SQLException {
        List<Bus> list = new ArrayList<>();
        String sql = "SELECT * FROM buses";

        try (Connection c = DBConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {

            while (rs.next()) {
                Bus b = new Bus();
                b.setId(rs.getInt("id"));
                b.setBusNumber(rs.getString("bus_number"));
                b.setFromCity(rs.getString("from_city"));
                b.setToCity(rs.getString("to_city"));
                b.setDeparture(rs.getTimestamp("departure").toLocalDateTime());
                b.setArrival(rs.getTimestamp("arrival").toLocalDateTime());
                b.setTotalSeats(rs.getInt("total_seats"));
                b.setAvailableSeats(rs.getInt("available_seats"));
                b.setFare(rs.getDouble("fare"));
                list.add(b);
            }
        }
        return list;
    }
}
