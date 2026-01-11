package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Question {

    // Question text shown to the user
    private final String text;

    // List of answer options (A–D)
    private final List<String> options;

    // Correct answer (A, B, C or D)
    private final char correct;

    // Difficulty level: E / M / H
    private final char difficulty;

    public Question(String text,
                    List<String> options,
                    char correct,
                    char difficulty) {

        // Basic validation for options
        if (options == null || options.size() < 4) {
            throw new IllegalArgumentException("Options must have 4 items");
        }

        this.text = text == null ? "" : text.trim();

        // Store only the first 4 options
        this.options = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            this.options.add(options.get(i));
        }

        this.correct = Character.toUpperCase(correct);
        this.difficulty = Character.toUpperCase(difficulty);
    }

    public String getText() {
        return text;
    }

    // Returns a copy to prevent external modification
    public List<String> getOptions() {
        return new ArrayList<>(options);
    }

    public char getCorrect() {
        return correct;
    }

    public char getDifficulty() {
        return difficulty;
    }

    // Checks whether the given answer matches the correct option
    public boolean isCorrect(String answer) {
        if (answer == null || answer.isEmpty()) {
            return false;
        }
        return Character.toUpperCase(answer.trim().charAt(0)) == correct;
    }

    // Returns index of correct option (0–3)
    public int getCorrectIndex() {
        int index = correct - 'A';
        return (index >= 0 && index <= 3) ? index : 0;
    }

    // Returns shuffled indexes of incorrect options
    public List<Integer> getWrongIndexes() {
        List<Integer> wrongIndexes = new ArrayList<>();
        int correctIndex = getCorrectIndex();

        for (int i = 0; i < 4; i++) {
            if (i != correctIndex) {
                wrongIndexes.add(i);
            }
        }

        Collections.shuffle(wrongIndexes);
        return wrongIndexes;
    }
}
