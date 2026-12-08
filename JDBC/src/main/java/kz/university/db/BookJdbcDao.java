package kz.university.db;

import java.sql.*;
import java.util.Optional;

public class BookJdbcDao {

    private final String dbUrl;

    public BookJdbcDao(String dbUrl) {
        this.dbUrl = dbUrl;
    }

    public void createTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS books (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    isbn TEXT NOT NULL,
                    price_grams INTEGER NOT NULL
                )
                """;

        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void save(Book book) {
        String sql = "INSERT INTO books (title, isbn, price_grams) VALUES (?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, book.title());
            pstmt.setString(2, book.isbn());
            pstmt.setInt(3, book.priceGrams());

            pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public Optional<Book> findByIsbn(String isbn) {
        String sql = "SELECT id, title, isbn, price_grams FROM books WHERE isbn = ?";

        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, isbn);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Book book = new Book(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getString("isbn"),
                            rs.getInt("price_grams")
                    );

                    return Optional.of(book);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }
}
