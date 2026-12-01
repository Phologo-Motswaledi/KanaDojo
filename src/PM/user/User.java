/*
Author:         Phologo Motswaledi
Year:           2026
Program Name:   KanaDojo
Class Name:     User

Function:
 * The User class represents a single KanaDojo user.
 * It stores information such as user's name, surname, password (hashed), etc.
 */
package PM.user;

public class User {
    private String name;
    private String surname;
    private String encodedPassword;
    private int totalScore;
    private int totalQuizzes;

    public User(String name, String surname, String encodedPassword, int totalScore, int totalQuizzes) {
        this.name = name;
        this.surname = surname;
        this.encodedPassword = encodedPassword;
        this.totalScore = totalScore;
        this.totalQuizzes = totalQuizzes;
    }
    
    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }
    
    public String getEncodedPassword() {
        return encodedPassword;
    }
    
    public int getTotalScore() {
        return totalScore;
    }

    public int getTotalQuizzes() {
        return totalQuizzes;
    }

    @Override
    public String toString() {
        return name + "\t" + surname + "\t" + encodedPassword + " \t" + totalScore + "\t" + totalQuizzes;
    }
    
    public void increaseTotalScore(int score) {
        if (score >= 0)
            totalScore += score;
    }

    public void increaseTotalQuizzes() {
        totalQuizzes++;
    }

}