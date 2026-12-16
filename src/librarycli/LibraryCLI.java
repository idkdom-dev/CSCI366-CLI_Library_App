package librarycli;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * 
 * @author caeden.francis
 * @author domanick.gehrking
 * @author eddward.matthews
 */
public class LibraryCLI {

    private static final Scanner scanner = new Scanner(System.in);

    private static User currentUser = null;
    private static final Checkout checkout = new Checkout();
    private static final Reports reports = new Reports();

    private static boolean running = true;

    public static void main(String[] args) {

        System.out.println("==================================");
        System.out.println("     LIBRARY MANAGEMENT SYSTEM");
        System.out.println("==================================");

        while (running) {
            try {
                if (currentUser == null) {
                    guestMenu();
                } else {
                    mainMenu();
                }
            } catch (SQLException e) {
                System.out.println("A database error occurred: "
                        + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }

        System.out.println("Thank you for using the Library System!");
        scanner.close();
    }

    // GUEST MENU
    private static void guestMenu() throws SQLException {

        System.out.println("\n========== MAIN MENU ==========");
        System.out.println("1. Browse Library");
        System.out.println("2. Log In");
        System.out.println("3. Create Account");
        System.out.println("4. Exit");
        System.out.print("Select an option: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> browseLibrary();
            case "2" -> login();
            case "3" -> createAccount();
            case "4" -> running = false;
            default -> System.out.println("Invalid selection.");
        }
    }

    // LOGGED-IN MAIN MENU
    private static void mainMenu() throws SQLException {

        System.out.println("\n========== LIBRARY MENU ==========");
        System.out.println("Welcome, " + currentUser.getName());
        System.out.println("1. Browse Library");
        System.out.println("2. My Checkouts");
        System.out.println("3. My Wishlist");
        System.out.println("4. My Account");
        if (isAdmin()) {
            System.out.println("5. Book Management");
            System.out.println("6. Library Reports");
        }
        System.out.println("0. Log Out");
        System.out.print("Select an option: ");
        
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> browseLibrary();
            case "2" -> checkoutMenu();
            case "3" -> wishlistMenu();
            case "4" -> accountMenu();
            case "5" -> {
                if (isAdmin()) {
                    bookManagementMenu();
                } else {
                    System.out.println("Access denied.");
                }
            }
            case "6" -> {
                if (isAdmin()) {
                    reportsMenu();
                } else {
                    System.out.println("Access denied.");
                }
            }
            case "0" -> {
                currentUser = null;
                System.out.println("You have been logged out.");
            }
            default -> System.out.println("Invalid selection.");
        }
    }

    // AUTHENTICATION
    private static void login() throws SQLException {

        System.out.println("\n========== LOGIN ==========");
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        User authenticatedUser = User.authenticate(email, password);
        if (authenticatedUser != null) {
            currentUser = authenticatedUser;
            System.out.println("Welcome, " + currentUser.getName() + "!");
        } else {
            System.out.println("Invalid email or password.");
        }
    }

    private static void createAccount() {

        System.out.println("\n========== CREATE ACCOUNT ==========");
        System.out.print("First name: ");
        String firstName = scanner.nextLine().trim();
        System.out.print("Last name: ");
        String lastName = scanner.nextLine().trim();
        System.out.print("Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("Phone number: ");
        String phone = scanner.nextLine().trim();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        try {
            // New accounts always receive the USER role.
            User newUser = new User(
                    0,
                    firstName,
                    lastName,
                    email,
                    phone,
                    "Active",
                    password,
                    "USER"
            );
            newUser.save();
            // Automatically log in the newly created user.
            currentUser = User.authenticate(email, password);

            if (currentUser != null) {
                System.out.println("\nAccount created successfully!");
                System.out.println("Welcome, " + currentUser.getName() + "!");
            } else {
                System.out.println("\nAccount created, but automatic login failed.");
                System.out.println("Please log in using your new account.");
            }
        } catch (IOException e) {
            System.out.println("\nError creating account: " + e.getMessage());
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().equals("23505")) {
                System.out.println("\nAn account with that email already exists.");
            } else {
                System.out.println("\nDatabase error: " + e.getMessage());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("\nInvalid account information: " + e.getMessage());
        }
    }
    
    private static boolean isAdmin() {

        if (currentUser == null) {
            return false;
        }
        return currentUser.getRole().equalsIgnoreCase("ADMIN");
    }

    // LIBRARY BROWSING
    private static void browseLibrary() throws SQLException {

        boolean browsing = true;
        while (browsing) {
            System.out.println("\n========== BROWSE LIBRARY ==========");
            System.out.println("1. View All Books");
            System.out.println("2. Search Books by Title");
            System.out.println("3. View Book Details");
            System.out.println("0. Back");
            System.out.print("Select an option: ");

            switch (scanner.nextLine().trim()) {
                case "1" -> displayAllBooks();
                case "2" -> {
                    System.out.print("Enter book title: ");
                    String search = scanner.nextLine().trim();
                    List<Book> results = Book.searchByTitle(search);
                    displayBooks(results);
                }
                case "3" -> displayBookDetails();
                case "0" -> browsing = false;
                default -> System.out.println("Invalid selection.");
            }
        }
    }

    private static void displayAllBooks() throws SQLException {

        List<Book> books = Book.getAllBooks();
        displayBooks(books);
    }

    private static void displayBooks(List<Book> books) throws SQLException {

        if (books == null || books.isEmpty()) {
            System.out.println("No books found.");
            return;
        }

        System.out.println("\n========== BOOKS ==========");

        for (Book book : books) {
            System.out.println("----------------------------------");
            System.out.println("Book ID: " + book.getBookId());
            System.out.println("Title: " + book.getTitle());
            System.out.println("ISBN: " + book.getISBN());
            System.out.println("Available Copies: " + book.getAvailableQuantity() + "/" + book.getQuantity());
        }
        System.out.println("----------------------------------");
    }

    private static void displayBookDetails() throws SQLException {

        System.out.print("Enter Book ID: ");
        int bookId = Integer.parseInt(scanner.nextLine().trim());
        Book book = Book.findById(bookId);
        if (book == null) {
            System.out.println("Book not found.");
            return;
        }
        System.out.println("\n========== BOOK DETAILS ==========");
        System.out.println("Title: " + book.getTitle());
        System.out.println("Publisher: " + book.getPublisher());
        System.out.println("Year: " + book.getPublishYear());
        System.out.println("ISBN: " + book.getISBN());
        System.out.println("Authors: " + book.getAuthors());
        System.out.println("Genres: " + book.getGenres());
        System.out.println("Purchase Price: " + book.getPrice());
        System.out.println("Total Copies: " + book.getQuantity());
        System.out.println("Available Copies: " + book.getAvailableQuantity());
        if (currentUser != null) {
            System.out.println("\n1. Add to Wishlist");
            System.out.println("0. Back");
            System.out.print("Select an option: ");
            String choice = scanner.nextLine().trim();
            if (choice.equals("1")) {
                Wishlist entry = new Wishlist(
                    currentUser.getUserID(),
                    bookId,
                    true
                );
                entry.save();
                System.out.println("Book added to wishlist!");
            }
        }
    }

    // CHECKOUT MENU
    private static void checkoutMenu() throws SQLException {

        boolean active = true;
        while (active) {
            System.out.println("\n========== MY CHECKOUTS ==========");
            System.out.println("1. Check Out a Book");
            System.out.println("2. Return a Book");
            System.out.println("3. View Number of Books Checked Out");
            System.out.println("0. Back");
            System.out.print("Select an option: ");
            
            switch (scanner.nextLine().trim()) {
                case "1" -> assignBook();
                case "2" -> returnBook();
                case "3" -> {
                    int total = checkout.userBookTotal(currentUser.getUserID());
                    System.out.println("Books currently checked out: " + total);
                }
                case "0" -> active = false;
                default -> System.out.println("Invalid selection.");
            }
        }
    }

    private static void assignBook() throws SQLException {

        System.out.print("Enter Book ID to check out: ");
        int bookId = Integer.parseInt(scanner.nextLine().trim());
        Book book = Book.findById(bookId);
        if (book == null) {
            System.out.println("Book not found.");
            return;
        }
        int available = book.getAvailableQuantity();
        if (available <= 0) {
            System.out.println("This book is currently unavailable.");
            return;
        }
        System.out.println("Book: " + book.getTitle());
        System.out.println("ISBN: " + book.getISBN());
        System.out.println("Available copies: " + available);
        System.out.print("Would you like to check out this book? (Y/N): ");
        if (scanner.nextLine().trim().equalsIgnoreCase("Y")) {
            checkout.assign(currentUser.getUserID(), bookId);
            System.out.println("Book checked out successfully!");
        } else {
            System.out.println("Checkout cancelled.");
        }
    }

    private static void returnBook() throws SQLException {

        System.out.print("Enter Book ID to return: ");
        int bookId = Integer.parseInt(scanner.nextLine().trim());
        checkout.unassign(currentUser.getUserID(), bookId);
        System.out.println("Return request submitted.");
    }

    // WISHLIST MENU
    private static void wishlistMenu() throws SQLException {

        boolean active = true;
        while (active) {
            System.out.println("\n========== MY WISHLIST ==========");
            System.out.println("1. View Wishlist");
            System.out.println("2. Add Book");
            System.out.println("3. Remove Book");
            System.out.println("4. Toggle Notifications");
            System.out.println("0. Back");
            System.out.print("Select an option: ");
            
            switch (scanner.nextLine().trim()) {
                case "1" -> displayWishlist();
                case "2" -> addToWishlist();
                case "3" -> removeFromWishlist();
                case "4" -> toggleNotifications();
                case "0" -> active = false;
                default -> System.out.println("Invalid selection.");
            }
        }
    }

    private static void displayWishlist() throws SQLException {

        List<Wishlist> entries = Wishlist.getWishlistForUser(currentUser.getUserID());
        if (entries.isEmpty()) {
            System.out.println("Your wishlist is empty.");
            return;
        }
        System.out.println("\n========== WISHLIST ==========");
        for (Wishlist entry : entries) {
            Book book = entry.getBook();
            if (book != null) {
                System.out.println(
                    "Wishlist ID: " + entry.getWishlistId()
                    + " | Book: " + book.getTitle()
                    + " | Available: " + entry.getAvailableCopies()
                    + " | Notifications: "
                    + (entry.getNotificationEnabled() ? "ON" : "OFF")
                );
            }
        }
    }

    private static void addToWishlist() throws SQLException {

        System.out.print("Enter Book ID: ");
        int bookId = Integer.parseInt(scanner.nextLine().trim());
        Book book = Book.findById(bookId);
        if (book == null) {
            System.out.println("Book not found.");
            return;
        }
        Wishlist entry = new Wishlist(currentUser.getUserID(), bookId, true);
        entry.save();
        System.out.println("Book added to your wishlist.");
    }

    private static void removeFromWishlist() throws SQLException {

        displayWishlist();
        System.out.print("Enter Wishlist ID to remove: ");
        int wishlistId = Integer.parseInt(scanner.nextLine().trim());
        List<Wishlist> entries = Wishlist.getWishlistForUser(currentUser.getUserID());
        for (Wishlist entry : entries) {
            if (entry.getWishlistId() == wishlistId) {
                entry.delete();
                System.out.println("Wishlist entry removed.");
                return;
            }
        }
        System.out.println("Wishlist entry not found.");
    }

    private static void toggleNotifications() throws SQLException {

        displayWishlist();
        System.out.print("Enter Wishlist ID: ");
        int wishlistId = Integer.parseInt(scanner.nextLine().trim());
        List<Wishlist> entries = Wishlist.getWishlistForUser(currentUser.getUserID());
        for (Wishlist entry : entries) {
            if (entry.getWishlistId() == wishlistId) {
                boolean newSetting = !entry.getNotificationEnabled();
                entry.setNotificationEnabled(newSetting);
                System.out.println("Notifications " + (newSetting ? "enabled." : "disabled."));
                return;
            }
        }
        System.out.println("Wishlist entry not found.");
    }

    // ACCOUNT MANAGEMENT
    private static void accountMenu() {

        System.out.println("\n========== MY ACCOUNT ==========");
        System.out.println("Name: " + currentUser.getName());
        System.out.println("Email: " + currentUser.getEmail());
        System.out.println("Phone: " + currentUser.getPhoneNum());
        System.out.println("Status: " + currentUser.getStatus());
        System.out.println("\n1. Update Account");
        System.out.println("2. Deactivate Account");
        System.out.println("0. Back");
        System.out.print("Select an option: ");
        switch (scanner.nextLine().trim()) {
            case "1" -> updateAccount();
            case "2" -> deactivateAccount();
            case "0" -> { /* Return to main menu */ }
            default -> System.out.println("Invalid selection.");
        }
    }
    
        private static void updateAccount() {

        System.out.println("\n========== UPDATE ACCOUNT ==========");
        System.out.println("Leave a field blank to keep its current value.");
        try {
            System.out.print("New first name: ");
            String firstName = scanner.nextLine().trim();
            System.out.print("New last name: ");
            String lastName = scanner.nextLine().trim();
            System.out.print("New email: ");
            String email = scanner.nextLine().trim();
            System.out.print("New phone number: ");
            String phone = scanner.nextLine().trim();
            System.out.print("New password: ");
            String password = scanner.nextLine();

            if (!firstName.isEmpty()) {
                currentUser.setFirstName(firstName);
            }
            if (!lastName.isEmpty()) {
                currentUser.setLastName(lastName);
            }
            if (!email.isEmpty()) {
                currentUser.setEmail(email);
            }
            if (!phone.isEmpty()) {
                currentUser.setPhoneNum(phone);
            }
            if (!password.isEmpty()) {
                currentUser.setPassword(password);
            }
            currentUser.update();
            System.out.println("\nAccount updated successfully!");

        } catch (IllegalArgumentException e) {
            System.out.println("\nInvalid input: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("\nPassword error: " + e.getMessage());
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                System.out.println("\nThat email address is already in use.");
            } else {
                System.out.println("\nDatabase error: " + e.getMessage());
            }
        }
    }

    private static void deactivateAccount() {

        System.out.println("\n========== DEACTIVATE ACCOUNT ==========");
        System.out.println("Are you sure you want to deactivate your account?");
        System.out.println("You will be logged out and won't be able to log in again.");
        System.out.print("Enter Y to confirm or N to cancel: ");

        String choice = scanner.nextLine().trim();
        if (choice.equalsIgnoreCase("Y")) {
            try {
                currentUser.deactivateUser();
                System.out.println("\nYour account has been deactivated.");
                currentUser = null;
            } catch (SQLException e) {
                System.out.println("\nUnable to deactivate account: " + e.getMessage());
            }
        } else {
            System.out.println("Account deactivation cancelled.");
        }
    }


    // ADMIN: BOOK MANAGEMENT
    private static void bookManagementMenu() throws SQLException {

        if (!isAdmin()) {
            System.out.println("Access denied.");
            return;
        }
        boolean active = true;
        while (active) {
            System.out.println("\n========== BOOK MANAGEMENT ==========");
            System.out.println("1. Add Book");
            System.out.println("2. Update Book");
            System.out.println("3. Remove Book");
            System.out.println("4. View All Books");
            System.out.println("0. Back");
            System.out.print("Select an option: ");
            
            switch (scanner.nextLine().trim()) {
                case "1" -> addBook();
                case "2" -> updateBook();
                case "3" -> removeBook();
                case "4" -> displayAllBooks();
                case "0" -> active = false;
                default -> System.out.println("Invalid selection.");
            }
        }
    }

    private static void addBook() throws SQLException {

        System.out.print("Title: ");
        String title = scanner.nextLine().trim();
        System.out.print("Publisher: ");
        String publisher = scanner.nextLine().trim();
        System.out.print("Publication Year (blank if unknown): ");
        String yearInput = scanner.nextLine().trim();
        Integer year = yearInput.isEmpty() ? null : Integer.parseInt(yearInput);
        System.out.print("Purchase Price (blank if unknown): ");
        String priceInput = scanner.nextLine().trim();
        BigDecimal price = priceInput.isEmpty() ? null : new BigDecimal(priceInput);
        System.out.print("Replacement Cost (blank if unknown): ");
        String replacementInput = scanner.nextLine().trim();
        BigDecimal replacement = replacementInput.isEmpty() ? null : new BigDecimal(replacementInput);
        System.out.print("ISBN: ");
        String isbn = scanner.nextLine().trim();
        
        Book book = new Book(title, publisher, year, price, replacement, isbn);
        book.save();
        System.out.println("Book added successfully. ID: " + book.getBookId());
    }

    private static void updateBook() throws SQLException {

        System.out.print("Enter Book ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        Book book = Book.findById(id);
        if (book == null) {
            System.out.println("Book not found.");
            return;
        }
        System.out.println("Leave a field blank to keep its current value.");
        System.out.print("New Title (" + book.getTitle() + "): ");
        String title = scanner.nextLine().trim();
        System.out.print("New Publisher (" + book.getPublisher() + "): ");
        String publisher = scanner.nextLine().trim();
        if (!title.isEmpty()) {
            book.setTitle(title);
        }
        if (!publisher.isEmpty()) {
            book.setPublisher(publisher);
        }
        book.update();
        System.out.println("Book updated successfully.");
    }

    private static void removeBook() throws SQLException {

        System.out.print("Enter Book ID: ");
        int id = Integer.parseInt(scanner.nextLine().trim());
        Book book = Book.findById(id);
        if (book == null) {
            System.out.println("Book not found.");
            return;
        }
        System.out.println("Are you sure you want to delete " + book.getTitle() + "? (Y/N)");
        if (scanner.nextLine().trim().equalsIgnoreCase("Y")) {
            book.delete();
            System.out.println("Book deleted.");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    // ADMIN: REPORTS
    private static void reportsMenu() throws SQLException {

        if (!isAdmin()) {
            System.out.println("Access denied.");
            return;
        }
        boolean active = true;
        while (active) {
            System.out.println("\n========== LIBRARY REPORTS ==========");
            System.out.println("1. Number of Books Checked Out");
            System.out.println("2. Most Popular Book");
            System.out.println("3. Most Active User");
            System.out.println("4. User Report");
            System.out.println("0. Back");
            System.out.print("Select an option: ");
            switch (scanner.nextLine().trim()) {
                case "1" -> System.out.println(
                    "Books checked out: " + reports.bookCheckedOut());
                case "2" -> {
                    String popular = reports.popularBook();
                    if (!popular.isBlank()) {
                        System.out.println("Most popular book: " + popular);
                    } else {
                        System.out.println("No checkout data available.");
                    }
                }
                case "3" -> {
                  String activeUser = reports.mostActive();
                    if (activeUser != null) {
                        System.out.println("Most active user: " + activeUser);
                    } else {
                        System.out.println("No user data available.");
                    }
                }
               case "4" -> {
                   System.out.println("Please Enter User ID (Int)");
                   int userSelection = Integer.parseInt(scanner.nextLine().trim());
                   System.out.println(reports.userReport(userSelection));
                }
                case "0" -> active = false;
                default -> System.out.println("Invalid selection.");
            } 
        }
    }
}
