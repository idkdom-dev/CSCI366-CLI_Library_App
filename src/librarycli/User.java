package librarycli;

import java.io.IOException;
import java.time.Instant;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author edward.matthews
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

        if (fN != null && fN.length() <= 100 && !fN.isBlank()) {
            firstName = fN;
        } else {
            throw new IOException("Invalid Input for First Name. Verify"
                    + " That String is not Blank and is under 100 char.");
        }

        if (lN != null && lN.length() <= 100 && !lN.isBlank()) {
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
        if (aS != null && aS.length() <= 30) {
            if (aS.equalsIgnoreCase("Active")
                    || aS.equalsIgnoreCase("Deactivated")
                    || aS.equalsIgnoreCase("Inactive")) {
                accountStatus = aS;
            } else {
                throw new IOException("Invalid Account Status.");
            }
        } else {
            throw new IOException("Invalid Input for Account Status. Verify"
                    + " That Input is only Active, Inactive or Deactivated"
                    + " And that String Length is under 30");
        }

        if (rL != null && rL.length() <= 20) {
            if (rL.equalsIgnoreCase("User") || rL.equalsIgnoreCase("Admin")) {
                Role = rL.toUpperCase();
            } else {
                throw new IOException("Invalid Role.");
            }
        } else {
            throw new IOException("Invalid Input for Role. Verify"
                    + " That Input is only Admin or User"
                    + " And that String Length is under 20");
        }

        // if this fails, congrats you somehow broke space and time.
        createdAt = Instant.now();

        // evil try-catch block in the constructor
        try {
            passHash = passToHash(pW);
        } catch (NoSuchAlgorithmException e) {
            throw new IOException("Unable to hash password.", e);
        }
    }

    // Constructor for an existing user retrieved from the database
    private User(ResultSet rs) throws SQLException {

        this.userID = rs.getInt("user_id");
        this.firstName = rs.getString("first_name");
        this.lastName = rs.getString("last_name");
        this.Email = rs.getString("email");
        this.phoneNumber = rs.getString("phone_number");
        this.passHash = rs.getString("password_hash");

        Timestamp timestamp = rs.getTimestamp("created_at");
        this.createdAt = timestamp != null ? timestamp.toInstant() : null;

        this.accountStatus = rs.getString("account_status");
        this.Role = rs.getString("user_role");
    }

    // converts the raw password to a password hash.
    public static String passToHash(String pass)
            throws NoSuchAlgorithmException {

        if (pass == null) {
            throw new IllegalArgumentException("Password cannot be null.");
        }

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
        Pattern phonePat = Pattern.compile("^(\\+?1)?[0-9]\\d{2}[0-9]\\d{2}\\d{4}$");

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
        return this.createdAt == null ? null : this.createdAt.toString();
    }

    // this should never be called outside of methods that need it in other
    // classes
    public int getUserID() {
        return this.userID;
    }

    //returns every single book's title in the book Array.
    public String getBooks() {
        if (this.Books == null) {
            return "";
        }

        StringBuilder bookTitleArray = new StringBuilder();

        for (int i = 0; i < this.Books.length; i++) {
            if (this.Books[i] != null) {
                bookTitleArray.append(this.Books[i].getTitle()).append(" ");
            }
        }

        return bookTitleArray.toString().trim();
    }

    public void setFirstName(String firstName) {
        if (firstName == null || firstName.isBlank()
                || firstName.length() > 100) {
            throw new IllegalArgumentException("Invalid first name.");
        }

        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        if (lastName == null || lastName.isBlank()
                || lastName.length() > 100) {
            throw new IllegalArgumentException("Invalid last name.");
        }

        this.lastName = lastName;
    }

    public void setEmail(String email) {
        if (!isValidEmail(email) || email.length() > 255) {
            throw new IllegalArgumentException("Invalid email address.");
        }

        this.Email = email;
    }

    public void setPhoneNum(String phone) {
        if (!isValidPhone(phone) || phone.length() >= 25) {
            throw new IllegalArgumentException("Invalid phone number.");
        }

        this.phoneNumber = phone;
    }

    public void setPassword(String password) throws IOException {
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        try {
            this.passHash = passToHash(password);
        } catch (NoSuchAlgorithmException e) {
            throw new IOException("Unable to hash password.", e);
        }
    }

    // deactivates user account, TO-DO in checkout make sure to check that
    // status does not equal Deactivated
    public void deactivateUser() throws SQLException {
        if (accountStatus.equalsIgnoreCase("Deactivated")) {
            return;
        }

        this.accountStatus = "Deactivated";
        update();
    }

    // converts the user's password attempt into hash and compares the two to
    // see if they match. the default case is false.

    // note: this is the only way this can work
    public boolean validatePass(String passTry) {
        try {
            return passToHash(passTry).equals(this.passHash);
        } catch (NoSuchAlgorithmException | IllegalArgumentException e) {
            return false;
        }
    }

    public String getRole() {
        return this.Role;
    }

    // methods for database:

    // Inserts this User object into the database
    public void save() throws SQLException {

        String sqlQuery = """
            INSERT INTO library_user
                (first_name, last_name, email, password_hash,
                 phone_number, created_at, account_status, user_role)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conStr = DatabaseConnection.getConnection();
             PreparedStatement preparedSTMT = conStr.prepareStatement(
                     sqlQuery, Statement.RETURN_GENERATED_KEYS)) {

            preparedSTMT.setString(1, firstName);
            preparedSTMT.setString(2, lastName);

            // make sure email is distinct.
            preparedSTMT.setString(3, Email);
            preparedSTMT.setString(4, passHash);
            preparedSTMT.setString(5, phoneNumber);
            preparedSTMT.setTimestamp(6, Timestamp.from(createdAt));
            preparedSTMT.setString(7, accountStatus);
            preparedSTMT.setString(8, Role);

            preparedSTMT.executeUpdate();

            try (ResultSet PK = preparedSTMT.getGeneratedKeys()) {
                if (PK.next()) {
                    this.userID = PK.getInt(1);
                }
            }
        }
    }

    // Updates an existing User object in the database
    public void update() throws SQLException {

        String sqlQuery = """
            UPDATE library_user
            SET first_name = ?,
                last_name = ?,
                email = ?,
                password_hash = ?,
                phone_number = ?,
                account_status = ?,
                user_role = ?
            WHERE user_id = ?
            """;

        try (Connection conStr = DatabaseConnection.getConnection();
             PreparedStatement preparedSTMT = conStr.prepareStatement(sqlQuery)) {

            preparedSTMT.setString(1, firstName);
            preparedSTMT.setString(2, lastName);
            preparedSTMT.setString(3, Email);
            preparedSTMT.setString(4, passHash);
            preparedSTMT.setString(5, phoneNumber);
            preparedSTMT.setString(6, accountStatus);
            preparedSTMT.setString(7, Role);
            preparedSTMT.setInt(8, userID);

            preparedSTMT.executeUpdate();
        }
    }

    public void delete() throws SQLException {

        String sqlQuery = "DELETE FROM library_user WHERE user_id = ?";

        try (Connection conStr = DatabaseConnection.getConnection();
             PreparedStatement preparedSTMT = conStr.prepareStatement(sqlQuery)) {

            preparedSTMT.setInt(1, userID);
            preparedSTMT.executeUpdate();
        }
    }

    public static User retrieveUserByID(int UID) throws SQLException {

        String sqlQuery = """
            SELECT * FROM library_user
            WHERE user_id = ?
            """;

        try (Connection conStr = DatabaseConnection.getConnection();
             PreparedStatement preparedSTMT = conStr.prepareStatement(sqlQuery)) {

            preparedSTMT.setInt(1, UID);

            try (ResultSet rs = preparedSTMT.executeQuery()) {
                if (rs.next()) {
                    return new User(rs);
                }
            }
        }

        return null;
    }

    // Retrieves a user by email and verifies their password
    public static User authenticate(String email, String password)
            throws SQLException {

        String sqlQuery = """
            SELECT * FROM library_user
            WHERE email = ?
              AND account_status = 'Active'
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlQuery)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User(rs);

                    if (user.validatePass(password)) {
                        return user;
                    }
                }
            }
        }

        return null;
    }

    public static List<User> searchByFirstName(String search)
            throws SQLException {

        List<User> Users = new ArrayList<>();

        String sqlQuery = """
            SELECT * FROM library_user
            WHERE first_name ILIKE ?
            ORDER BY first_name
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement preparedSTMT = conn.prepareStatement(sqlQuery)) {

            preparedSTMT.setString(1, "%" + search + "%");

            try (ResultSet rs = preparedSTMT.executeQuery()) {
                while (rs.next()) {
                    Users.add(new User(rs));
                }
            }
        }

        return Users;
    }

    public static List<User> searchByLastName(String search)
            throws SQLException {

        List<User> Users = new ArrayList<>();

        String sqlQuery = """
            SELECT * FROM library_user
            WHERE last_name ILIKE ?
            ORDER BY last_name
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement preparedSTMT = conn.prepareStatement(sqlQuery)) {

            preparedSTMT.setString(1, "%" + search + "%");

            try (ResultSet rs = preparedSTMT.executeQuery()) {
                while (rs.next()) {
                    Users.add(new User(rs));
                }
            }
        }

        return Users;
    }
}
