/*
package repository;

import domain.Customer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerRepository {
    private final Map<String, Customer> customersById = new HashMap<>();

    public List<Customer> findAll() {
        return new ArrayList<>(customersById.values());
    }

    public void save(Customer customer) {
        customersById.put(customer.getId(), customer);
    }
}*/
package repository;

import domain.Customer;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerRepository {

    public void save(Customer customer) {
        String sql = "INSERT INTO CUSTOMER (ID, NAME, EMAIL) VALUES (?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customer.getId());
            ps.setString(2, customer.getName());
            ps.setString(3, customer.getEmail());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error saving customer", e);
        }
    }

    public Optional<Customer> findById(String id) {
        String sql = "SELECT * FROM CUSTOMER WHERE ID = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Customer customer = new Customer(
                        rs.getString("EMAIL"),
                        rs.getString("ID"),
                        rs.getString("NAME")
                );
                return Optional.of(customer);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching customer", e);
        }

        return Optional.empty();
    }

    public List<Customer> findAll() {
        List<Customer> list = new ArrayList<>();

        String sql = "SELECT * FROM CUSTOMER";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Customer customer = new Customer(
                        rs.getString("EMAIL"),
                        rs.getString("ID"),
                        rs.getString("NAME")
                );
                list.add(customer);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching customers", e);
        }

        return list;
    }
}
