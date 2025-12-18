package repository;

import domain.Transaction;
import domain.Type;
import util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {

    // Insert transaction (timestamp MySQL auto handles)
    public void insert(Transaction tx, Connection conn) throws SQLException {
        String sql = "INSERT INTO TRANSACTION_RECORD " +
                "(ID, ACCOUNT_NUMBER, TX_TYPE, AMOUNT, DESCRIPTION) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tx.getId());
            ps.setString(2, tx.getAccountNumber());
            ps.setString(3, tx.getType().name());
            ps.setDouble(4, tx.getAmount());
            ps.setString(5, tx.getNote());
            ps.executeUpdate();
        }
    }

    // Without external connection
    public void insert(Transaction tx) {
        try (Connection conn = DBUtil.getConnection()) {
            insert(tx, conn);
        } catch (Exception e) {
            throw new RuntimeException("Failed to insert transaction", e);
        }
    }

    // Fetch transactions by account
    public List<Transaction> findByAccount(String accountNumber) {
        List<Transaction> list = new ArrayList<>();

        String sql = "SELECT ID, ACCOUNT_NUMBER, TX_TYPE, AMOUNT, CREATED_AT, DESCRIPTION " +
                "FROM TRANSACTION_RECORD WHERE ACCOUNT_NUMBER = ? ORDER BY CREATED_AT DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Transaction tx = new Transaction(
                        rs.getString("ACCOUNT_NUMBER"),
                        rs.getDouble("AMOUNT"),
                        rs.getString("ID"),
                        rs.getString("DESCRIPTION"),
                        rs.getTimestamp("CREATED_AT").toLocalDateTime(),
                        Type.valueOf(rs.getString("TX_TYPE"))
                );
                list.add(tx);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error fetching transactions", e);
        }

        return list;
    }
}
