package librarycli;

import java.io.IOException;
import java.time.Instant;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author edward.matthewws
 * @version 1.2
 * @Desc: Contains the Instantiation Variables and Methods for the User Class
 * @update(1.1): Added Validation for the Constructor and its variables.
 * @update(1.2): Added SQL Methods
 */
public class User {
    private int userID;
    private String firstName;
    private String lastName;
    private String passHash;
    private String Email;
    private String phoneNumber;
    private Instant createdAt;
    private String accountStatus;
    private Book[] Books;
    private String Role;

    //constructor.
    public User(int ID, String fN, String lN, String Em, String pN, String aS,
            String pW, String rL) throws IOException {

        userID = ID;

        if (fN.length() <= 100 && !fN.isBlank()) {
            firstName = fN;
        } else {
            throw new IOException("Invalid Input for First Name. Verify"
                    + " That String is not Blank and is under 100 char.");
        }

        if (lN.length() <= 100 && !lN.isBlank()) {
            lastName = lN;
        } else {
            throw new IOException("Invalid Input for Last Name. Verify"
                    + " That String is not Blank and is under 100 char.");
        }

        if (isValidEmail(Em) && Em.length() <= 255) {
            Email = Em;
        } else {
            throw new IOException("Invalid Input for Email. Verify"
                    + " That String is properly formatted and under 255 char ");
        }

        if (isValidPhone(pN) && pN.length() < 25) {
            phoneNumber = pN;
        } else {
            throw new IOException("Invalid Input for Phone-Number. Verify"
                    + " That String is properly formatted and under 25 char ");
        }

        // so long as the Account Status is not blank and falls into the 
        // "Active", "Inactive", or "Deactivated" categories. 
        if (!aS.isBlank() && aS.length() <= 30) {
            if (aS.equalsIgnoreCase("Active") || aS.equalsIgnoreCase("Deactivated")
                    || aS.equalsIgnoreCase("Inactive")) {
                accountStatus = aS;
            }
        } else {
            throw new IOException("Invalid Input for Account Status. Verify"
                    + " That Input is only Active, Inactive or Deactivated"
                    + " And that String Length is under 30");
        }
                if (!rL.isBlank() && rL.length() <= 20) {
            if (rL.equalsIgnoreCase("User") || aS.equalsIgnoreCase("Admin")){
                Role = rL;
            }
        } else {
            throw new IOException("Invalid Input for Role. Verify"
                    + " That Input is only Admin or User"
                    + " And that String Length is under 20");
        }

        // if this fails, congrats you somehow broke space and time. 
        createdAt = Instant.now();

        // Books = B;
        // evil try-catch block in the constructor 
        try {
            passHash = passToHash(pW);
        } catch (NoSuchAlgorithmException e) {
            System.out.println("Invalid Character or Password is Null");
            System.out.println("Error Code: " + e.getMessage());
        }
    }

    // converts the raw password to a password hash.
    public static String passToHash(String pass) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] mdInProg = md.digest(pass.getBytes(StandardCharsets.UTF_8));
        BigInteger enCyNum = new BigInteger(1, mdInProg);
        StringBuilder stringHex = new StringBuilder(enCyNum.toString(16));
        while (stringHex.length() < 64) {
            stringHex.insert(0, '0');
        }
        return stringHex.toString();
    }

    public static boolean isValidEmail(String e) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@"
                + "(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        Pattern p = Pattern.compile(emailRegex);
        return e != null && p.matcher(e).matches();
    }

    public static boolean isValidPhone(String p) {
        Pattern phonePat
                = Pattern.compile("^(\\+?1)?[0-9]\\d{2}[0-9]\\d{2}\\d{4}$");
        if (p == null || p.isBlank()) {
            return false;
        }
        String trimPhone = p.replaceAll("[\\s\\-.()]", "");
        return phonePat.matcher(trimPhone).matches();
    }

    //returns the first and last name, in the format: Last, First
    public String getName() {
        return this.lastName + ", " + this.firstName;
    }

    public String getEmail() {
        return this.Email;
    }

    public String getPhoneNum() {
        return this.phoneNumber;
    }

    public String getStatus() {
        return this.accountStatus;
    }

    public String getCreationTime() {
        Instant creationTime = this.createdAt;
        String creationStr = creationTime.toString();
        return creationStr;
    }

    // this should never be called outside of methods that need it in other
    // classes
    public int getUserID() {
        return this.userID;
    }

    //returns every single book's title in the book Array.
    public String getBooks() {
        String bookTitleArray = "";
        for (int i = 0; i > this.Books.length; i++) {
            // bookTitleArray += this.Books[i].getTitle() + " ";
        }
        return bookTitleArray;
    }

    public void setFirstName(String F) {
        if (!F.isBlank()) {
            this.firstName = F;
        }
    }

    public void setLastName(String L) {
        if (!L.isBlank()) {
            this.lastName = L;
        }
    }

    // deactivates user account, TO-DO in checkout make sure to check that
    // status does not equal Deactivated
    public void deactivateUser() {
        this.accountStatus = "Deactivated";
    }
    // converts the user's password attempt into hash and compares the two to
    // see if they match. the default case is false.

    // note: this is the only way this can work
    public boolean validatePass(String passTry) {
        boolean doesMatch = false;
        try {

            if (passToHash(passTry).equals(this.passHash)) {
                doesMatch = true;
            }
        } catch (NoSuchAlgorithmException e) {
            System.out.println("");
            doesMatch = false;
        }
        return doesMatch;
    }

    // methods for database:
    public void save() throws SQLException {
        String sqlQuery = """
        Insert into library_user (first_name, last_name, email,
                          password_hash, phone_number, created_at, 
                          account_status) values (?,?,?,?,?,?,?)""";
        try (Connection conStr = DatabaseConnection.getConnection(); PreparedStatement preparedSTMT = conStr.prepareStatement(sqlQuery,
                Statement.RETURN_GENERATED_KEYS)) {
            preparedSTMT.setString(1, firstName);
            preparedSTMT.setString(2, lastName);
            // make sure email is distinct.
            preparedSTMT.setString(3, Email);
            preparedSTMT.setString(4, passHash);
            preparedSTMT.setString(5, phoneNumber);
            preparedSTMT.setString(6, createdAt.toString());
            preparedSTMT.setString(7, accountStatus);

            preparedSTMT.executeUpdate();
            try (ResultSet PK = preparedSTMT.getGeneratedKeys()) {
                if (PK.next()) {
                    this.userID = PK.getInt(1);
                }
            }
        }
    }

    public void update() throws SQLException {
        String sqlQuery = """
        update library_user set first_name = ?, 
                            last_name = ?, email,
                          password_hash = ?,
                          phone_number = ?,
                          account_status = ?
                          where user_id = ?""";
        try (Connection conStr = DatabaseConnection.getConnection(); PreparedStatement preparedSTMT = conStr.prepareStatement(sqlQuery)) {
            preparedSTMT.setString(1, firstName);
            preparedSTMT.setString(2, lastName);
            // make sure email is distinct.
            preparedSTMT.setString(3, Email);
            preparedSTMT.setString(4, passHash);
            preparedSTMT.setString(5, phoneNumber);
            preparedSTMT.setString(6, createdAt.toString());
            preparedSTMT.setString(7, accountStatus);
            preparedSTMT.setInt(8, userID);
            preparedSTMT.executeUpdate();
        }
    }

    public void delete() throws SQLException {
        String sqlQuery = "Delete from library_user where user_ID = ?";
        try (Connection conStr = DatabaseConnection.getConnection(); PreparedStatement preparedSTMT = conStr.prepareStatement(sqlQuery)) {
            preparedSTMT.setInt(1, userID);
            preparedSTMT.executeUpdate();
        }
    }

    public static User retrieveUserByID(int UID) throws SQLException {
        String sqlQuery = "Select * from library_user where user_ID = ?";
        try (Connection conStr = DatabaseConnection.getConnection(); PreparedStatement preparedSTMT = conStr.prepareStatement(sqlQuery)) {
            preparedSTMT.setInt(1, UID);

            try (ResultSet rs = preparedSTMT.executeQuery()) {
                if (rs.next()) {
                    //    return new User(rs);
                }
            }
        }
        return null;
    }

    public static List<User> searchByFirstName(String search) throws SQLException {

        List<User> Users = new ArrayList<>();

        String sqlQuery = """
            SELECT * FROM library_user
            WHERE first_name ILIKE ?
            ORDER BY first_name
            """;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement preparedSTMT = conn.prepareStatement(sqlQuery)) {

            preparedSTMT.setString(1, "%" + search + "%");

            try (ResultSet rs = preparedSTMT.executeQuery()) {
                while (rs.next()) {
                    // Users.add(new User(rs));
                }
            }
        }
        return Users;
    }

    public static List<User> searchByLastName(String search) throws SQLException {

        List<User> Users = new ArrayList<>();

        String sqlQuery = """
            SELECT * FROM library_user
            WHERE last_name ILIKE ?
            ORDER BY last_name
            """;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement preparedSTMT = conn.prepareStatement(sqlQuery)) {

            preparedSTMT.setString(1, "%" + search + "%");

            try (ResultSet rs = preparedSTMT.executeQuery()) {
                while (rs.next()) {
                    // Users.add(new User(rs));
                }
            }
        }
        return Users;
    }
    public List<String> getAuthors() throws SQLException {

        List<String> books = new ArrayList<>();

        String sql = """
            SELECT a.title,
            FROM book b
            JOIN book_author ba ON a.author_id = ba.author_id
            WHERE ba.book_id = ?
            ORDER BY a.last_name, a.first_name
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userID);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    books.add(
                        rs.getString("first_name") + " "
                        + rs.getString("last_name")
                    );
                }
            }
        }

        return books;
    }
    public String getRole(){
        return this.getRole();
    }

}
