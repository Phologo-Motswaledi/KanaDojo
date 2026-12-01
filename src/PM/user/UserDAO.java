/*
Author:         Phologo Motswaledi
Year:           2026
Program Name:   KanaDojo
Class Name:     UserDAO

Function:
 *  - UserDAO handles the storage and retrieval of user information in the database
 */
package PM.user;

import PM.util.*;
import java.sql.SQLException;
import java.util.ArrayList;

public class UserDAO {
    private final DBConnection db = new DBConnection();
    
    public ArrayList<User> loadUsers() {
        try {
            ArrayList<User> users = new ArrayList<>();
            String allLines = db.processResultSet(db.query("SELECT * FROM Users;"));
            String[] lines = allLines.split("\n");
            
            if (allLines.trim().isEmpty()) {
                return users;
            }
            
            // Format of lines[i]: ClientID#Name#Surname#HashedPassword#TotalScore#TotalQuizzes
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i];
                String[] parts = line.split("#");
                users.add(new User(parts[1], parts[2], parts[3], Integer.parseInt(parts[4]), Integer.parseInt(parts[5])));  
            }
            return users;
        } catch (SQLException e) {
            DialogUtils.showError("Unable to load the users from the database.");
        }
        return new ArrayList<>();
    }
    
    public boolean addUser(User user) {
        // INSERT SQL
        try {
            String insert = "INSERT INTO Users (Name, Surname, [Hashed Password], [Total Score], [Total Quizzes])" +
            " VALUES ('" + user.getName() + "', '" + user.getSurname()+ "', '" + user.getEncodedPassword() + "', " +
             user.getTotalScore() + ", " + user.getTotalQuizzes() + ");";
            
            int rowsAffected = db.update(insert);
            return rowsAffected == 1;
        } catch (SQLException e) {
            DialogUtils.showError("Unable to register the user because the account could not be saved.");
        }
        
        return false;
    }

    public User findUser(String name, String surname) {
        // SELECT SQL
        try {
            String query = "SELECT * FROM Users WHERE Name = '"+ name +"' AND Surname = '"+ surname +"';";
            String line = db.processResultSet(db.query(query));
            String[] parts = line.split("#");
            
            //Format of Database: ClientID#Name#Surname#HashedPassword#TotalScore#TotalQuizzes
            if (!parts[0].isEmpty())
                return new User(parts[1], parts[2], parts[3], Integer.parseInt(parts[4]), Integer.parseInt(parts[5].trim()));  
        } catch (SQLException ex) {
            DialogUtils.showError("Unable to retrieve the user's account information.");
        }
        
        return null;
    }

    public boolean userExists(String name, String surname) {
        if (findUser(name, surname) != null)
            return true;
        else
            return false;
    }

    public void updateQuizStatistics(User user) {
        // UPDATE SQL
        try {
            String update1 = "UPDATE Users SET [Total Score] = "+ user.getTotalScore() 
                    +" WHERE Name = '"+ user.getName() +"' AND "
                    + "Surname = '"+ user.getSurname() +"';";
            String update2 = "UPDATE Users SET [Total Quizzes] = "+ user.getTotalQuizzes()
                    +" WHERE Name = '"+ user.getName() +"' AND "
                    + "Surname = '"+ user.getSurname() +"';";
            db.update(update1);
            db.update(update2);
        } catch (SQLException e) {
            DialogUtils.showError("Unable to update the user's quiz statistics.");
        }
    }

    public java.sql.ResultSet getTopUsers() {
        try {
            String query = "SELECT TOP 20 "
                        + "Name, Surname, "
                        + "[Total Score] AS [Correct Answers], "
                        + "ROUND(([Total Score] * 100.0) "
                        + "/ (20.0 * [Total Quizzes]), 1) "
                        + " AS Accuracy "
                        + "FROM Users "
                        + "WHERE [Total Quizzes] > 0 "
                        + "ORDER BY "
                        + "[Total Score] DESC, "
                        + "([Total Score] * 100.0) "
                        + "/ (20.0 * [Total Quizzes]) DESC;";
            
            return db.query(query);
            
        } catch (SQLException e) {
            DialogUtils.showError("Unable to load the scoreboard from the database.");
        }
        return null;
    }

}
