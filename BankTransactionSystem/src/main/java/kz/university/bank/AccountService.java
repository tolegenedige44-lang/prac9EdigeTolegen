package kz.university.bank;

import java.sql.*;
import java.nio.file.*;
import java.io.IOException;

public class AccountService {

    private final String dbUrl;

    public AccountService(String dbUrl) {
        this.dbUrl = dbUrl;
    }

    public void createTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS accounts (
                    id INTEGER PRIMARY KEY,
                    balance INTEGER NOT NULL
                )
                """;

        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);

            stmt.executeUpdate(
                    "INSERT OR IGNORE INTO accounts VALUES (1, 10000)"
            );

            stmt.executeUpdate(
                    "INSERT OR IGNORE INTO accounts VALUES (2, 5000)"
            );

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public TransactionResult transferMoney(
            long fromId, long toId, long amountGrams) {

        if (amountGrams <= 0 || fromId == toId) {
            return new TransactionResult.DbFailure(
                    "Invalid transfer parameters");
        }

        try (Connection conn = DriverManager.getConnection(dbUrl)) {

            conn.setAutoCommit(false);

            try {
                long balance;

                String checkSql =
                        "SELECT balance FROM accounts WHERE id = ?";

                try (PreparedStatement pstmt =
                             conn.prepareStatement(checkSql)) {

                    pstmt.setLong(1, fromId);

                    try (ResultSet rs = pstmt.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return new TransactionResult.DbFailure(
                                    "Sender account not found");
                        }

                        balance = rs.getLong("balance");
                    }
                }

                if (balance < amountGrams) {
                    conn.rollback();

                    return new TransactionResult.InsufficientFunds(
                            "Not enough money!");
                }

                String updateSql =
                        "UPDATE accounts SET balance = balance + ? WHERE id = ?";

                try (PreparedStatement pstmt =
                             conn.prepareStatement(updateSql)) {

                    pstmt.setLong(1, -amountGrams);
                    pstmt.setLong(2, fromId);

                    if (pstmt.executeUpdate() != 1) {
                        throw new SQLException("Sender update failed");
                    }

                    pstmt.setLong(1, amountGrams);
                    pstmt.setLong(2, toId);

                    if (pstmt.executeUpdate() != 1) {
                        throw new SQLException("Receiver update failed");
                    }
                }

                conn.commit();

                String log = "Transfer: " + amountGrams +
                        " from account " + fromId +
                        " to account " + toId + "\n";

                Files.writeString(
                        Path.of("transactions.log"),
                        log,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND
                );

                return new TransactionResult.Success(
                        "Transfer completed successfully!");

            } catch (SQLException e) {
                conn.rollback();

                return new TransactionResult.DbFailure(e.getMessage());

            } catch (IOException e) {
                return new TransactionResult.DbFailure(
                        "Transfer completed, but log writing failed: "
                                + e.getMessage());
            }

        } catch (SQLException e) {
            return new TransactionResult.DbFailure(e.getMessage());
        }
    }

    public void showAccounts() {
        String sql = "SELECT * FROM accounts";

        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println(
                        "Account ID: " + rs.getLong("id") +
                                ", Balance: " + rs.getLong("balance")
                );
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
