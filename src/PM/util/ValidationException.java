/*
Author:         Phologo Motswaledi
Year:           2026
Program Name:   KanaDojo
Class Name:     ValidatorException

Function:
 *  - ValidationException is a custom exception class used to handle validation 
      errors separately from other system errors. 
 */

package PM.util;

public class ValidationException extends Exception{
    private String message;
    
    public ValidationException(String message) {
        super(message);
    }
}
