/*
package service;

import domain.Transaction;
import repository.AccountRepository;
import repository.TransactionRepository;
import util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TransactionService {

    private final AccountRepository accountRepo = new AccountRepository();
    private final TransactionRepository txRepo = new TransactionRepository();

    public void performTransaction(Transaction tx) throws Exception {

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);

            try {
                // 1) Lock account row
                String sql = "SELECT BALANCE FROM ACCOUNT WHERE ACCOUNT_NUMBER = ? FOR UPDATE";
                double currentBalance;

                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, tx.getAccountNumber());
                    ResultSet rs = ps.executeQuery();

                    if (!rs.next()) {
                        throw new RuntimeException("Account not found: " + tx.getAccountNumber());
                    }

                    currentBalance = rs.getDouble("BALANCE");
                }

                // 2) Calculate new balance
                double newBalance = currentBalance;

                if (tx.getType().name().equals("DEPOSIT")) {
                    newBalance += tx.getAmount();
                } else if (tx.getType().name().equals("WITHDRAWAL")) {
                    if (currentBalance < tx.getAmount()) {
                        throw new RuntimeException("Insufficient balance");
                    }
                    newBalance -= tx.getAmount();
                }

                // 3) Insert transaction
                txRepo.insert(tx, conn);

                // 4) Update account balance
                accountRepo.updateBalance(tx.getAccountNumber(), newBalance, conn);

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex;
            }
        }
    }
}
*/
