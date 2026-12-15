package librarycli;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author domanick.gehrking
 */
public class Wishlist {

    // Wishlist table attributes
    private int wishlistId;
    private int userId;
    private int bookId;
    private boolean notificationEnabled;
    private LocalDate dateAdded;

    // Constructor for creating a new wishlist entry
    public Wishlist(int userId, int bookId, boolean notificationEnabled) {

        this.userId = userId;
        this.bookId = bookId;
        this.notificationEnabled = notificationEnabled;
        this.dateAdded = LocalDate.now();
    }

    // Constructor for an existing wishlist entry
    private Wishlist(ResultSet rs) throws SQLException {

        this.wishlistId = rs.getInt("wishlist_id");
        this.userId = rs.getInt("user_id");
        this.bookId = rs.getInt("book_id");
        this.notificationEnabled = rs.getBoolean("notification_enabled");

        Date date = rs.getDate("date_added");
        this.dateAdded = (date != null) ? date.toLocalDate() : null;
    }

    // Getters

    public int getWishlistId() {
        return wishlistId;
    }

    public int getUserId() {
        return userId;
    }

    public int getBookId() {
        return bookId;
    }

    public boolean getNotificationEnabled() {
        return notificationEnabled;
    }

    public LocalDate getDateAdded() {
        return dateAdded;
    }

    // Setters

    public void setNotificationEnabled(boolean enabled) throws SQLException {

        String sql = """
            UPDATE wishlist
            SET notification_enabled = ?
            WHERE wishlist_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, enabled);
            stmt.setInt(2, wishlistId);

            stmt.executeUpdate();

            this.notificationEnabled = enabled;
        }
    }

    // Database methods

    // Adds this wishlist entry to the database
    public void save() throws SQLException {

        String sql = """
            INSERT INTO wishlist
                (user_id, book_id, notification_enabled)
            VALUES (?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, bookId);
            stmt.setBoolean(3, notificationEnabled);

            stmt.executeUpdate();

            // Retrieve generated wishlist ID
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    this.wishlistId = keys.getInt(1);
                }
            }
        }
    }

    // Removes this wishlist entry from the database
    public void delete() throws SQLException {

        String sql = """
            DELETE FROM wishlist
            WHERE wishlist_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, wishlistId);
            stmt.executeUpdate();
        }
    }

    // Retrieves all wishlist entries belonging to a user
    public static List<Wishlist> getWishlistForUser(int userId)
            throws SQLException {

        List<Wishlist> wishlist = new ArrayList<>();

        String sql = """
            SELECT *
            FROM wishlist
            WHERE user_id = ?
            ORDER BY date_added DESC
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    wishlist.add(new Wishlist(rs));
                }
            }
        }

        return wishlist;
    }

    // Retrieves the book associated with this wishlist entry
    public Book getBook() throws SQLException {

        return Book.findById(bookId);
    }

    // Returns the number of available copies of this book
    public int getAvailableCopies() throws SQLException {

        String sql = """
            SELECT COUNT(*)
            FROM book_copy
            WHERE book_id = ?
              AND status = 'AVAILABLE'
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bookId);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // Checks whether this book is currently available
    public boolean isAvailable() throws SQLException {

        return getAvailableCopies() > 0;
    }
}

