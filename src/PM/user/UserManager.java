/*
Author:         Phologo Motswaledi
Year:           2026
Program Name:   KanaDojo
Class Name:     UserManager
 
Function:
 *  - Loads and stores user information using the UserDAO class.
 *  - Formats and validates registration and login information.
 *  - Prevents duplicate user accounts from being registered.
 *  - Hashes and encodes passwords before registering new users.
 *  - Authenticates users by verifying their login credentials.
 *  - Tracks the currently logged-in user and handles logging out.
 */
package PM.user;

import java.io.*;
import java.util.*;
import javax.swing.*;
import PM.util.*;

public class UserManager {
    private List<User> users = new ArrayList<>();
    UserDAO dao = new UserDAO();
    
    // Track the currently logged-in user
    private User currentUser;
    
    public UserManager() {
        users = dao.loadUsers();
    }
    
    
    // Get the currently logged-in user
    public User getCurrentUser() {
        return currentUser;
    }

    // Log out
    public void logout() {
        currentUser = null;
    }
    

    // Registers a new user and saves them to the database.
    public boolean registerUser(String name, String surname, String password) {
        try {
            // Format name and surname first
            name = Validator.formatName(name);
            surname = Validator.formatName(surname);

            // Validate the formatted input
            Validator.validateHumanName(name, "Name");
            Validator.validateHumanName(surname, "Surname");
            Validator.validatePassword(password);
            
            // Check if user already exists
            if (dao.userExists(name, surname))
                throw new ValidationException("A user with this name and surname already exists.");
            
            // Confirm Details
            String message = "Is the following information correct?\n\n" +
                    "Name:    \t" + name + "\n" +
                    "Surname: \t" + surname + "\n" +
                    "Password:\t" + password;
            boolean decision = DialogUtils.showConfirm(message);
            
            if (decision) {
                // Encode and save
                String encoded = PasswordUtils.hashAndEncodePassword(password);
                users.add(new User(name, surname, encoded, 0, 0));
                dao.addUser(new User(name, surname, encoded, 0, 0));
                DialogUtils.showInfo("Success", "User registered successfully!", 
                        "/resources/Success Registration.png", new java.awt.Color(206, 228, 241)); // Color: sky blue
                return true;
            }
            
        } catch (ValidationException v) {
            DialogUtils.showError(v);
        }       
        return false;
    }

    // Verifies a user's login credentials.
    public boolean authenticateUser(String name, String surname, String password){
        try {
            // Format name and surname first
            String formattedName = Validator.formatName(name);
            String formattedSurname = Validator.formatName(surname);

            // Validate the formatted input
            Validator.validateHumanName(formattedName, "Name");
            Validator.validateHumanName(formattedSurname, "Surname");
            Validator.validatePassword(password);

            // Check if there are any users in memory
            if (users.isEmpty()) {
                throw new ValidationException("No registered users found. Please sign up first.");
            }

            // Look for a match
            User user = dao.findUser(formattedName, formattedSurname);
            if (user != null) {
                // Name and surname match — now verify password
                if (PasswordUtils.verifyPassword(password, user.getEncodedPassword())) {
                    // Successful login
                    DialogUtils.showInfo("Success","Login successful!",
                            "/resources/Success Login.png", new java.awt.Color(37, 237, 53)); // Color: Green
                    currentUser = user;
                    return true;
                } else {
                    throw new ValidationException("Incorrect password. Please try again.");
                }    
            }

            // If no match found
            throw new ValidationException("User not found. Please check your details or sign up first.");
            
        } catch (ValidationException v) {
            DialogUtils.showError(v);
        }
        return false;
    }
    
    public void updateUserScore(int score) {
        currentUser.increaseTotalScore(score);
        currentUser.increaseTotalQuizzes();
        dao.updateQuizStatistics(currentUser);
    }
    
    public java.sql.ResultSet getScoreboardData() {
        return dao.getTopUsers();
    }
}

