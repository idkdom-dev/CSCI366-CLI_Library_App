package librarycli;

/**
 *
 * @author caeden.francis
 */
import java.sql.*;

public class Checkout {

    private int BookID;
    private int UserID;

    private Date coDate;
    private Date ciDate;
    private Date rDate;

    private double fee;

    public Checkout(Date coDate, Date ciDate, Date rDate) {
        this.coDate = coDate;
        this.ciDate = ciDate;
        this.rDate = rDate;
    }

    private void assign(int u, int b) throws SQLException {
        String find = """
            SELECT copy_id FROM book_copy
            WHERE book_id = ? AND status = 'AVAILABLE'
            ORDER BY copy_id LIMIT 1 FOR UPDATE
            """;

        String insert = """
            INSERT INTO checkout
                (user_id, copy_id, checkout_date, due_date, status)
            VALUES (?, ?, ?, ?, 'CHECKED_OUT')
            """;

        String update = "UPDATE book_copy SET status = 'CHECKED_OUT' "
                + "WHERE copy_id = ?";

        if (coDate == null || ciDate == null) {
            throw new SQLException("Checkout and due dates are required.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement findStmt = conn.prepareStatement(find); PreparedStatement insertStmt = conn.prepareStatement(insert); PreparedStatement updateStmt = conn.prepareStatement(update)) {

                findStmt.setInt(1, b);
                int copyID;

                try (ResultSet rs = findStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Book is unavailable.");
                    }
                    copyID = rs.getInt("copy_id");
                }

                insertStmt.setInt(1, u);
                insertStmt.setInt(2, copyID);
                insertStmt.setDate(3, coDate);
                insertStmt.setDate(4, ciDate);
                insertStmt.executeUpdate();

                updateStmt.setInt(1, copyID);
                updateStmt.executeUpdate();

                conn.commit();
                UserID = u;
                BookID = b;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void unassign(int u, int b) throws SQLException {
        String find = """
            SELECT c.checkout_id, c.copy_id
            FROM checkout c
            JOIN book_copy bc ON c.copy_id = bc.copy_id
            WHERE c.user_id = ? AND bc.book_id = ?
                AND c.return_date IS NULL
            ORDER BY c.checkout_date, c.checkout_id
            LIMIT 1 FOR UPDATE OF bc
            """;

        String updateCheckout = """
            UPDATE checkout
            SET return_date = ?, status = 'RETURNED'
            WHERE checkout_id = ? AND return_date IS NULL
            """;

        String updateCopy = "UPDATE book_copy SET status = 'AVAILABLE' "
                + "WHERE copy_id = ?";

        if (rDate == null) {
            throw new SQLException("Return date is required.");
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement findStmt = conn.prepareStatement(find); PreparedStatement checkoutStmt = conn.prepareStatement(updateCheckout); PreparedStatement copyStmt = conn.prepareStatement(updateCopy)) {

                findStmt.setInt(1, u);
                findStmt.setInt(2, b);
                int checkoutID;
                int copyID;

                try (ResultSet rs = findStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Checkout not found.");
                    }
                    checkoutID = rs.getInt("checkout_id");
                    copyID = rs.getInt("copy_id");
                }

                checkoutStmt.setDate(1, rDate);
                checkoutStmt.setInt(2, checkoutID);
                if (checkoutStmt.executeUpdate() != 1) {
                    throw new SQLException("Checkout already returned.");
                }

                copyStmt.setInt(1, copyID);
                copyStmt.executeUpdate();

                conn.commit();
                UserID = u;
                BookID = b;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private boolean IsAvailable(String ISBN) throws SQLException {
        return numAvailable(ISBN) > 0;
    }

    private int numAvailable(String ISBN) throws SQLException {

        String sql = "SELECT COUNT(*) FROM book_copy bc "
                + "JOIN book b ON bc.book_id = b.book_id "
                + "WHERE b.isbn = ? AND bc.status = 'AVAILABLE'";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, ISBN);

            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int UserBookTotal(int b) throws SQLException {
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

    private double feeCalculation(int daysLate, double rate) {
        if (daysLate > 0) {
            fee = daysLate * rate;
        } else {
            fee = 0.0;
        }
        return fee;
    }

    private double fee() {
        return fee;
    }
}
