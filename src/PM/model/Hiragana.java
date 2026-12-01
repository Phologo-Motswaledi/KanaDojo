/*
Author:         Phologo Motswaledi
Year:           2026
Program Name:   KanaDojo
Class Name:     Hiragana

Function:
 *  - Represents a single Hiragana character.
 *  - Stores its romanji, description, and image paths.
 *  - Provides helper methods for retrieving display names and file-safe names.
 *  - Used by LearningManager and QuizManager to build lessons and quizzes.
 */
package PM.model;

import java.util.Objects;

public class Hiragana {
    private String romanji;
    
    public Hiragana(String romanji) {
        this.romanji = romanji;
    } 
    
    @Override
    public boolean equals(Object obj) {
        if (obj == null || (this.getClass() != obj.getClass()) )
            return false;
        
        Hiragana other = (Hiragana) obj;
        return java.util.Objects.equals(this.romanji, other.romanji);
    }
    
    public String getRomanji () {
        return romanji;
    }
    
    public String getImageFilePath () {
        return "/resources/hiragana/image/background/" + romanji + ".png";
    }
    
    public String getImageFileTransBackPath() {
        return "/resources/hiragana/image/transparent/" + romanji + ".png";
    }
    public String getAudioResourcePath () {
        return "/resources/hiragana/audio/" + romanji + ".wav";
    }
    
    public String toString() {
        return romanji;
    }
}
