/*
Author:         Phologo Motswaledi
Year:           2026
Program Name:   KanaDojo
Class Name:     Hiragana Question

Function:
 *  - Represents a quiz question in KanaDojo.
 *  - Can be either multiple-choice or free-text input.
 *  - Stores the correct Hiragana answer and possible options.
 *  - Provides methods to check correctness and retrieve question details.
 */
package PM.quiz;

import PM.model.Hiragana;

public class HiraganaQuestion {
    private final String questionText;
    private final Hiragana correctHiragana;
    private final Hiragana[] options;
    private final boolean multipleChoice;
    private HiraganaQuestion currentQuestion;
    
    // Multiple-choice constructor
    public HiraganaQuestion(String questionText, Hiragana correctHiragana, Hiragana[] options) {
        this.questionText = questionText;
        this.correctHiragana = correctHiragana;
        this.options = options;
        this.multipleChoice = true;
    }

    // Typing question constructor
    public HiraganaQuestion(String questionText, Hiragana correctHiragana) {
        this.questionText = questionText;
        this.correctHiragana = correctHiragana;
        this.options = null;
        this.multipleChoice = false;
    }
    
    public Hiragana getOptionByLabel(String label) {
    switch (label.toUpperCase()) {
        case "A": return options[0];
        case "B": return options[1];
        case "C": return options[2];
        case "D": return options[3];
        default: return null;
    }
}
    
    public String getCorrectOptionLabel() {
        if (correctHiragana.equals(options[0])) 
            return "A";
        if (correctHiragana.equals(options[1])) 
            return "B";
        if (correctHiragana.equals(options[2])) 
            return "C";
        if (correctHiragana.equals(options[3])) 
            return "D";
        return null;
    }
    
    public String getQuestionText() { 
        return questionText; 
    }
    
    public Hiragana getCorrectHiragana() { 
        return correctHiragana; 
    }
    
    public Hiragana[] getOptions() { 
        return options; 
    }
    
    public boolean isMultipleChoice() { 
        return multipleChoice; 
    }
}