/*
Author:         Phologo Motswaledi
Year:           2026
Program Name:   KanaDojo
Class Name:     FileUtils

Function:
 *  - The FileUtils class handles reading textfiles for KanaDojo.
 *  - This keeps file-handling code separate from the rest of the logic.
 */
package PM.util;

import java.io.*;
import java.util.*;

public class FileUtils {
    
    public static final String HIRAGANA_MC_FILE = "src/textfiles/HiraganaMC.txt";
    public static final String HIRAGANA_TYPING_FILE = "src/textfiles/HiraganaTyping.txt";
    

    // Reads all lines from a text file and returns them as a list.
    public static List<String> readAllLines(String filePath) throws IOException {
        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ( ((line = reader.readLine()) != null) && !line.trim().isEmpty()) {
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }
        }
        return lines;
    }

}