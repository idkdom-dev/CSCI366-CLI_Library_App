
package librarycli;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Edward.Matthews
 * @version 1.0.0
 * @desc: contains the methods and variables for the Reports class
 * @desc: this class will handle user/book-creation, and report requests.
 */
public class Reports {
    
    public String popularBook() throws SQLException{
        // returns the book that appears the most in checkout.
        String output = "";
        String sqlQuery = """
            SELECT b.title FROM checkout c
            JOIN book_copy bc ON c.copy_id = bc.copy_id
            JOIN book b ON bc.book_id = b.book_id
            GROUP BY b.book_id, b.title
            ORDER BY COUNT(c.checkout_id) DESC
            LIMIT 1;
        """;
            try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sqlQuery)) {
            
            try(ResultSet rs = stmt.executeQuery()){
                while(rs.next()){
                    if (rs.next()) {
                        output = rs.getString("title");
                    }
                }
            }
        }
      return output;
    }
    public int bookCheckedOut() throws SQLException{
        // returns the total number of books currently checked out
        int out = 0;
        String sqlQuery = """
            SELECT COUNT(*)
            FROM checkout
            WHERE return_date IS NULL;
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlQuery)) {
            try(ResultSet rs = stmt.executeQuery()){
                while(rs.next()){
                    if (rs.next()) {
                        out = rs.getInt(1);
                    }
                }
            }
        }
        return out;
    }
    public String mostActive() throws SQLException{
        // insert query that selects the user_id from the checkout table
        // which has the most book's checked out. 
        String output = ""; 
        String sqlQuery = """
            SELECT u.first_name, u.last_name
            FROM library_user u
            JOIN checkout c ON u.user_id = c.user_id
            WHERE c.return_date IS NULL
            GROUP BY u.user_id, u.first_name, u.last_name
            ORDER BY COUNT(c.checkout_id) DESC
            LIMIT 1;
        """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlQuery)) {
                       
            try(ResultSet rs = stmt.executeQuery()){
                while(rs.next()){
                    if (rs.next()) {
                        output = rs.getString("first_name") + " " + rs.getString("last_name");
                    }
                }
            }
        }
        return output;
    }
    public String userReport(int uID) throws SQLException{
        // grabs the full user profile based on the ID. 
        String out = "";
        String sqlQuery = """
        SELECT first_name, last_name, email, phone_number,
               account_status, role
        FROM library_user
        WHERE user_id = ?;
        """;
        try(Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlQuery)){
            
           stmt.setInt(1, uID);
           
           try(ResultSet rs = stmt.executeQuery()){
               while(rs.next()){
                   if (rs.next()) {
                       out = "Name: " + rs.getString("first_name") + " "
                               + rs.getString("last_name") + "\n"
                               + "Email: " + rs.getString("email") + "\n"
                               + "Phone: " + rs.getString("phone_number") + "\n"
                               + "Status: " + rs.getString("account_status") + "\n"
                               + "Role: " + rs.getString("role");
                   }
               }
           }
        }
        return out;
    }
}
