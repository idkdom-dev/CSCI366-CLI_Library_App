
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
    private int userID;
    private int bookID;


    public String popularBook() throws SQLException{
        // returns the book that appears the most in checkout.
        String Output = "";
        String sqlQuery ="""
        select title from checkout
            group by book_id
            order by count(book_id) desc
            limit 1;
                         """;
               try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlQuery)) {
            
            stmt.setInt(1, bookID);
            
            try(ResultSet rs = stmt.executeQuery()){
                while(rs.next()){
                    Output = rs.toString();
                }
            }
        }
      return Output;
    }
    public int bookCheckedOut() throws SQLException{
        // returns the total number of books currently checked out
        int out = 0;
        String sqlQuery = """
            select count(book_id) from checkout;
                          """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlQuery)) {
            try(ResultSet rs = stmt.executeQuery()){
                while(rs.next()){
                    out += Integer.parseInt(rs.toString());
                }
            }
        }
        return out;
    }
    public String mostActive() throws SQLException{
        // insert query that selects the user_id from the checkout table
        // which has the most book's checked out. 
        String Output = ""; 
        String sqlQuery = """
            Select first_Name, last_Name from checkout
            group by user_id
            order by count(book_id) desc
            limit 1;
                          """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlQuery)) {
            
            stmt.setInt(1, userID);
            
            try(ResultSet rs = stmt.executeQuery()){
                while(rs.next()){
                    Output = rs.toString();
                }
            }
        }
        return Output;
    }
    public String userReport(int uID) throws SQLException{
        // grabs the full user profile based on the ID. 
        String Out = "";
        String sqlQuery = """
        select first_name, last_name, email, phone_number, account_status, role
            from library_user where user_id equals ?""";
        try(Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sqlQuery)){
            
           stmt.setInt(1, uID);
           
           try(ResultSet rs = stmt.executeQuery()){
               while(rs.next()){
                   Out += rs.toString();
               }
           }
        }
        return Out;
    }
}
