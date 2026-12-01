/*
Author:         Phologo Motswaledi
Year:           2026
Program Name:   KanaDojo
Class Name:     PasswordUtils
 
Function:
 *  - The PasswordUtils class handles password security functions.
 *  - It converts plain-text passwords into hashed and Base64-encoded strings
 *    before saving them to a file. It also verifies entered passwords by
 *    comparing them to their stored hash values.
 */
package PM.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class PasswordUtils {

    /*
     * Converts a plain-text password into a SHA-256 hash and encodes it using Base64.
     * This makes the stored password secure and unreadable in the database.
     * 
     * @param password the plain-text password entered by the user
     * @return a Base64-encoded hash of the password
     */
    
    
    /*  NB!!!
        ChatGPT generated this method.   */
    public static String hashAndEncodePassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256"); // create hasher
            byte[] hashedBytes = md.digest(password.getBytes());     // perform hashing
            return Base64.getEncoder().encodeToString(hashedBytes);  // convert to readable Base64
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error: Hashing algorithm not found.");
        }
    }

    
    public static boolean verifyPassword(String inputPassword, String storedHash) {
        String newHash = hashAndEncodePassword(inputPassword);
        return newHash.equals(storedHash);
    }
}