/*
Author:         Phologo Motswaledi
Year:           2026
Program Name:   KanaDojo
Class Name:     Validator

Function:
 *  - Validates user input (names, passwords, quiz answers).
 *  - Ensures formatting rules are followed.
 *  - Throws ValidationException on invalid input.
 */
package PM.util;

public class Validator {

    public static void validateHumanName(String value, String fieldLabel) throws ValidationException {
        if (value == null || value.isEmpty()) {
            throw new ValidationException(fieldLabel + " cannot be empty.");
        }

        if (!value.matches("^[A-Za-z]{2,30}$")) {
            if (value.length()==1)
                throw new ValidationException(fieldLabel + " is too short. Please enter at least 2 characters.");
            if(value.length() > 30)
                throw new ValidationException(fieldLabel + " is too long. " + fieldLabel + " cannot have more than 30 characters.");
            if (value.matches("^.*[\\s].*$"))
                throw new ValidationException(fieldLabel + " cannot have any spaces in it.");
            else
                if (value.matches("^.*[\\d\\W].*$"))
                    throw new ValidationException(fieldLabel + " cannot contain any special characters and numbers.");
        }
    }
    
    public static void validatePassword(String password) throws ValidationException {
        if (password == null || password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters long.");
        }
        if (!password.matches(".*\\d.*")) {
            throw new ValidationException("Password must contain at least one number.");
        }
        
    }
    
    public static String formatName(String name) {
        if (name == null || name.isEmpty()) {
            return name; // nothing to format
        }
        name = name.trim(); // remove extra spaces
        return Character.toUpperCase(name.charAt(0)) + name.substring(1).toLowerCase();
    }
    
    public static void validateInput(String userAnswer) throws ValidationException{
        String input = userAnswer.trim();
        if (input == null || input.isEmpty())
            throw new ValidationException("Please enter an answer.");
        if (!input.matches("^[A-Za-z]{1,3}$"))
            throw new ValidationException("Invalid Answer.\nPlease enter the sound the character makes. Example: a");
    }
}
