package quiz;

import model.Question;
import java.util.*;

public class QuizManager {

    // All questions received from loader
    private final List<Question> allQuestions;

    // Questions used in this quiz session (max 10)
    private final List<Question> quizQuestions;

    private int index = 0;
    private int score = 0;

    public QuizManager(List<Question> questions) {

        this.allQuestions = new ArrayList<>(questions);

        // Shuffle questions to randomize order
        Collections.shuffle(this.allQuestions);

        // Pick up to 10 questions
        int limit = Math.min(10, this.allQuestions.size());
        this.quizQuestions = new ArrayList<>(this.allQuestions.subList(0, limit));
    }

    // Checks if more questions are left
    public boolean hasNext() {
        return index < quizQuestions.size();
    }

    // Returns next question and moves index forward
    public Question next() {
        if (!hasNext()) return null;
        return quizQuestions.get(index++);
    }

    // Checks answer and updates score
    public boolean check(Question q, String ans) {
        boolean correct = q.isCorrect(ans);
        if (correct) {
            score++;
        }
        return correct;
    }

    public int getScore() {
        return score;
    }

    public int totalQuestions() {
        return quizQuestions.size();
    }

    // Returns current question number (1-based)
    public int getCurrentIndex() {
        return Math.min(index + 1, totalQuestions());
    }
}
