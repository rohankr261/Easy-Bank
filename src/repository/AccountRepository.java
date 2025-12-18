/*
package repository;

import domain.Account;

import java.util.*;

public class AccountRepository {
    private final Map<String, Account> accountsByNumber = new HashMap<>();

    public void save(Account account){
        accountsByNumber.put(account.getAccountNumber(),account);
    }


    public List<Account> findAll() {
        return new ArrayList<>(accountsByNumber.values());
    }

    public Optional<Account> findByNumber(String accountNumber) {
        return Optional.ofNullable(accountsByNumber.get(accountNumber));
    }

    public List<Account> findByCustomerId(String customerId) {
        List<Account> result = new ArrayList<>();
        for (Account account : accountsByNumber.values()){
            if (account.getCustomerId().equals(customerId)){
                result.add(account);
            }
        }
        return result;
    }
}
*/
package repository;

import domain.Account;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AccountRepository {

    public void save(Account account) {
        String sql = "INSERT INTO ACCOUNT (ACCOUNT_NUMBER, CUSTOMER_ID, BALANCE, ACCOUNT_TYPE) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, account.getAccountNumber());
            ps.setString(2, account.getCustomerId());
            ps.setDouble(3, account.getBalance());
            ps.setString(4, account.getAccountType());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error saving account", e);
        }
    }

    public List<Account> findAll() {
        List<Account> list = new ArrayList<>();

        String sql = "SELECT * FROM ACCOUNT";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Account acc = new Account(
                        rs.getString("ACCOUNT_NUMBER"),
                        rs.getString("CUSTOMER_ID"),
                        rs.getDouble("BALANCE"),
                        rs.getString("ACCOUNT_TYPE")
                );
                list.add(acc);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error fetching all accounts", e);
        }

        return list;
    }

    public Optional<Account> findByNumber(String accountNumber) {
        String sql = "SELECT * FROM ACCOUNT WHERE ACCOUNT_NUMBER = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Account acc = new Account(
                        rs.getString("ACCOUNT_NUMBER"),
                        rs.getString("CUSTOMER_ID"),
                        rs.getDouble("BALANCE"),
                        rs.getString("ACCOUNT_TYPE")
                );
                return Optional.of(acc);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding account", e);
        }

        return Optional.empty();
    }

    public List<Account> findByCustomerId(String customerId) {
        List<Account> list = new ArrayList<>();

        String sql = "SELECT * FROM ACCOUNT WHERE CUSTOMER_ID = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customerId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Account acc = new Account(
                        rs.getString("ACCOUNT_NUMBER"),
                        rs.getString("CUSTOMER_ID"),
                        rs.getDouble("BALANCE"),
                        rs.getString("ACCOUNT_TYPE")
                );
                list.add(acc);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error finding accounts by customer ID", e);
        }

        return list;
    }
    public void updateBalance(String accountNumber, double newBalance, Connection conn) throws SQLException {
        String sql = "UPDATE ACCOUNT SET BALANCE = ? WHERE ACCOUNT_NUMBER = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, newBalance);
            ps.setString(2, accountNumber);
            ps.executeUpdate();
        }
    }

}
