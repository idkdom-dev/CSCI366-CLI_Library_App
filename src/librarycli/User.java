package librarycli;

import java.io.IOException;
import java.time.Instant;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 *
 * @author edward.matthewws
 * @version 1.1
 * @Desc: Contains the Instantiation Variables and Methods for the User Class
 * @update(1.1): Added Validation for the Constructor and its variables.
 */
public class User {
    // TODO: MAKE AND USE TEST-CASES DO NOT FORGET THIS

    private int userID;
    private String firstName;
    private String lastName;
    private String passHash;
    private String Email;
    private String phoneNumber;
    private Instant createdAt;
    private String accountStatus;
    private Book[] Books;

    //constructor.
    public User(int ID, String fN, String lN, String Em, String pN, String aS,
            String pW, Book[] B) throws IOException {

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

        // if this fails, congrats you somehow broke space and time. 
        createdAt = Instant.now();

        Books = B;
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

    // READ: because of how phone regex is for the US/Canada a phone number
    // cannot start with the area code: 1.
    // hopefully I fixed this by changing the 2-9 to 0-9.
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

    // overwrites the current name with the new one. 
    // note: for the sake of quickness, it does both
    // I think this should ensure that if the input is blank, that the original
    // name is preserved, so to maintain the first/last name, just put a space
    public void setName(String F, String L) {
        if (!F.isBlank()) {
            this.firstName = F;
        }
        if (!L.isBlank()) {
            this.firstName = L;
        }
    }

    // deactivates user account, TO-DO in checkout make sure to check that
    // status does not equal Deactivated
    public void deactivateUser() {
        this.accountStatus = "Deactivated";
    }
    // converts the user's password attempt into hash and compares the two to
    // see if they match. the default case is false.

    // note: there is probably a better way of doing this that instead
    // reverse-digests the hash into a string then compares it directly
    // with the password input. ~~
    // Disregard that, turns out hashcode is a one-way algorithm, so you cannot
    // reverse it.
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
}
