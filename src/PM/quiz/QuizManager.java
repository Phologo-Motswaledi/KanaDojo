/*
Author:         Phologo Motswaledi
Year:           2026
Program Name:   KanaDojo
Class Name:     QuizManager

Function:
 *  - Loads Hiragana questions from text files,
 *  - randomly creates a 20-question quiz (10 MC + 10 Typing),
 *  - checks answers, and tracks the user's score.
 */
package PM.quiz;
 
import java.util.*;
import java.io.*;
import PM.quiz.*;
import PM.util.*;
import PM.model.Hiragana;

public class QuizManager {

    // All available questions (loaded from files)
    private final List<HiraganaQuestion> mcAll = new ArrayList<>();
    private final List<HiraganaQuestion> typingAll = new ArrayList<>();

    // Current active quiz (20 random questions)
    private final List<HiraganaQuestion> currentQuiz = new ArrayList<>();
    
    // Track quiz progress
    private int currentIndex = 0;
    private int score = 0;
    private HiraganaQuestion currentQuestion;
    
    // Randomizer for question shuffling
    private final Random rnd = new Random();
    
    
    public QuizManager() {
        loadAllMC(FileUtils.HIRAGANA_MC_FILE);
        loadAllTyping(FileUtils.HIRAGANA_TYPING_FILE);
    }

    // LOAD MULTIPLE CHOICE QUESTIONS 
    private void loadAllMC(String path) {
        try {
            List<String> lines = FileUtils.readAllLines(path);
            
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) 
                    continue;
                
                // Format: Question#Correct#A#B#C#D#
                String[] parts = line.split("#");
                if (parts.length != 6) {
                    System.err.println("Skipped malformed MC line at " + (i+1) + ": " + line);
                    continue;
                }
                
                String questionText = parts[0];
                Hiragana correct = new Hiragana(parts[1]);

                // Create options
                Hiragana[] options = new Hiragana[4];
                for (int j = 0; j < 4; j++) {
                    options[j] = new Hiragana(parts[j + 2]);
                }
                mcAll.add(new HiraganaQuestion(questionText, correct, options));
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            DialogUtils.showError("Could not load quiz data. \nPlease ensure that "
                    + "HiraganaMC.txt is present in the correct folder.");
        }
    }

    //  LOAD TYPING QUESTIONS
    private void loadAllTyping(String path) { 
        try {
            List<String> lines = FileUtils.readAllLines(path);
            String line;
            for (int i = 0; i < lines.size(); i++) {
                line = lines.get(i).trim();
                if (line.isEmpty()) 
                    continue;

                // Format: Question#Romanji
                String[] parts = line.split("#");
                if (parts.length != 2) {
                    System.err.println("Skipped malformed Typing line at " + (i+1) + ": " + line);
                    continue;
                }

                String questionText = parts[0];
                Hiragana correct = new Hiragana(parts[1]);
                
                typingAll.add(new HiraganaQuestion(questionText, correct));
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            DialogUtils.showError("Could not load quiz data. \nPlease ensure that "
                    + "HiraganaTyping.txt is present in the correct folder.");
        }
    }

    //  START NEW QUIZ
    public void startNewQuiz() {
        currentQuiz.clear();
        score = 0;
        currentIndex = 0;

        // Shuffle full lists
        List<HiraganaQuestion> mcCopy = new ArrayList<>(mcAll);
        List<HiraganaQuestion> typingCopy = new ArrayList<>(typingAll);

        Collections.shuffle(mcCopy, rnd);
        Collections.shuffle(typingCopy, rnd);
        
        currentQuiz.addAll(mcCopy.subList(0, 10));
        currentQuiz.addAll(typingCopy.subList(10, 20));

        // Shuffle the final 20-question list
        Collections.shuffle(currentQuiz, rnd);
    }
    
    //  NAVIGATION
    public boolean hasNextQuestion() {
        return currentIndex < currentQuiz.size();
    }
    
    public HiraganaQuestion getNextQuestion() {
        if (hasNextQuestion()) {
            currentQuestion = currentQuiz.get(currentIndex++);
            return currentQuestion;
        }
        return null;
    }
    
    public String checkAnswer(String userAnswer) {
        if (currentQuestion == null || userAnswer == null) 
            return null;

        Hiragana correct = currentQuestion.getCorrectHiragana();

        if (!currentQuestion.isMultipleChoice()) {
            // Typing mode: compare Romanji
            boolean correctTyped = correct.getRomanji().equalsIgnoreCase(userAnswer.trim());
            if (correctTyped) {
                score++;
                return "correct";
            } else {
                return correct.getRomanji();
            }
        }

        // Multiple choice: userAnswer is "A", "B", "C", or "D"
        Hiragana selected = currentQuestion.getOptionByLabel(userAnswer);
        boolean correctChoice = selected != null && selected.equals(correct);
        if (correctChoice)
            score++;

        // Return the correct option label ("A", "B", "C", or "D")
        return currentQuestion.getCorrectOptionLabel();
    }
    
    //  ACCESSOR & MUTATOR METHODS
    public int getScore() {
        return score;
    }

    public int getTotalQuestions() {
        return currentQuiz.size();
    }
    
    public HiraganaQuestion getCurrentQuestion() {
        return currentQuestion;
    }
}