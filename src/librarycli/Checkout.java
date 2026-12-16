package librarycli;

import java.sql.*;

/**
 *
 * @author caeden.francis
 */
public class Checkout {

    private int bookId;
    private int userId;

    private Date coDate;
    private Date ciDate;   
    private Date rDate;

    private double fee;

    public void assign(int u, int b) throws SQLException {
        String find = """
        SELECT copy_id FROM book_copy
        WHERE book_id = ? AND status = 'AVAILABLE'
        ORDER BY copy_id LIMIT 1 FOR UPDATE
        """;

        String insert = """
        INSERT INTO checkout
            (user_id, copy_id, checkout_date, due_date, status)
        VALUES (?, ?, CURRENT_DATE, CURRENT_DATE + 14, 'ACTIVE')
        RETURNING checkout_date, due_date
        """;

        String update = """
        UPDATE book_copy
        SET status = 'CHECKED_OUT'
        WHERE copy_id = ? AND status = 'AVAILABLE'
        """;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement findStmt = conn.prepareStatement(find); PreparedStatement insertStmt = conn.prepareStatement(insert); PreparedStatement updateStmt = conn.prepareStatement(update)) {

                findStmt.setInt(1, b);
                int copyId;

                try (ResultSet rs = findStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Book is unavailable.");
                    }
                    copyId = rs.getInt("copy_id");
                }

                insertStmt.setInt(1, u);
                insertStmt.setInt(2, copyId);

                Date checkoutDate;
                Date dueDate;

                try (ResultSet rs = insertStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Checkout was not created.");
                    }
                    checkoutDate = rs.getDate("checkout_date");
                    dueDate = rs.getDate("due_date");
                }
                
                updateStmt.setInt(1, copyId);
                if (updateStmt.executeUpdate() != 1) {
                    throw new SQLException("Could not reserve book copy.");
                }

                conn.commit();
                userId = u;
                bookId = b;
                coDate = checkoutDate;
                ciDate = dueDate;
                rDate = null;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    
public void unassign(int u, int b) throws SQLException {
    String find = """
        SELECT c.checkout_id, c.copy_id, c.checkout_date, c.due_date
        FROM checkout c
        JOIN book_copy bc ON c.copy_id = bc.copy_id
        WHERE c.user_id = ? AND bc.book_id = ?
            AND c.return_date IS NULL
        ORDER BY c.checkout_date, c.checkout_id
        LIMIT 1 FOR UPDATE OF bc, c
        """;

    String updateCheckout = """
        UPDATE checkout
        SET return_date = ?, status = 'RETURNED'
        WHERE checkout_id = ? AND return_date IS NULL
        """;

    String updateCopy = "UPDATE book_copy SET status = 'AVAILABLE' "
            + "WHERE copy_id = ?";

    Date returnDate = new Date(System.currentTimeMillis());

    try (Connection conn = DatabaseConnection.getConnection()) {
        conn.setAutoCommit(false);

        try (PreparedStatement findStmt = conn.prepareStatement(find);
             PreparedStatement checkoutStmt = conn.prepareStatement(updateCheckout);
             PreparedStatement copyStmt = conn.prepareStatement(updateCopy)) {

            findStmt.setInt(1, u);
            findStmt.setInt(2, b);

            int checkoutId;
            int copyId;
            Date checkoutDate;
            Date dueDate;

            try (ResultSet rs = findStmt.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Checkout not found.");
                }

                checkoutId = rs.getInt("checkout_id");
                copyId = rs.getInt("copy_id");
                checkoutDate = rs.getDate("checkout_date");
                dueDate = rs.getDate("due_date");
            }

            checkoutStmt.setDate(1, returnDate);
            checkoutStmt.setInt(2, checkoutId);

            if (checkoutStmt.executeUpdate() != 1) {
                throw new SQLException("Checkout already returned.");
            }

            copyStmt.setInt(1, copyId);
            copyStmt.executeUpdate();

            conn.commit();
            userId = u;
            bookId = b;
            coDate = checkoutDate;
            ciDate = dueDate;
            rDate = returnDate;

        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    }
}

    public boolean isAvailable(String isbn) throws SQLException {
        return numAvailable(isbn) > 0;
    }

    public int numAvailable(String isbn) throws SQLException {

        String sql = "SELECT COUNT(*) FROM book_copy bc "
                + "JOIN book b ON bc.book_id = b.book_id "
                + "WHERE b.isbn = ? AND bc.status = 'AVAILABLE'";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, isbn);

            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public int userBookTotal(int b) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM checkout
            WHERE user_id = ? AND return_date IS NULL
            """;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, b);

            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public double feeCalculation(int daysLate, double rate) {
        if (daysLate > 0) {
            fee = daysLate * rate;
        } else {
            fee = 0.0;
        }
        return fee;
    }

    public double fee() {
        return fee;
    }
}
