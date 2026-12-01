/*
Author:         Phologo Motswaledi
Year:           2026
Program Name:   KanaDojo
Class Name:     LearningManager

Function:
 *  - Loads all Hiragana characters from text files.
 *  - Provides access to the full list for learning mode.
 *  - Acts as the backend for the Learning screen.
 */
package PM.learning;

import PM.model.Hiragana;
import PM.quiz.*;
import PM.util.*;
import java.io.*;
import java.util.*;

public class LearningManager {
    private final List<Hiragana> hiraganaList = new ArrayList<>();

    public LearningManager() {
        loadAllHiragana();
    }

    private void loadAllHiragana() {
        try {
            List<String> lines = FileUtils.readAllLines(FileUtils.HIRAGANA_TYPING_FILE);
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.trim().isEmpty()) 
                    continue;
                
                // Format: Question#Romanji
                String[] parts = line.split("#");
                if (parts.length != 2) {
                    System.err.println("Skipped malformed Typing line at " + i + ": " + line);
                    continue;
                }
                hiraganaList.add(new Hiragana(parts[1]));
            }
        } catch (IOException e) {
            e.printStackTrace();
            DialogUtils.showError("Could not load learning files. \nPlease ensure that "
                    + "HiraganaTyping.txt is present in the correct folder.");
        }
    }

    public List<Hiragana> getAll() {
        return Collections.unmodifiableList(hiraganaList);
    }
    
}
