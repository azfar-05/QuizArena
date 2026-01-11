package data;

import model.Question;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuestionLoader {

    // Folder containing question text files
    private static final String QUESTIONS_FOLDER = "src/questions/";

    // Loads questions based on category and selected difficulty
    public static List<Question> loadCategory(String categoryFileName, char selectedDifficulty)
            throws IOException {

        Path filePath = Path.of(QUESTIONS_FOLDER + categoryFileName);

        List<Question> easy = new ArrayList<>();
        List<Question> medium = new ArrayList<>();
        List<Question> hard = new ArrayList<>();

        if (!Files.exists(filePath)) {
            throw new IOException("Question file not found: " + filePath);
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                // Skip empty lines and comments
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                /*
                 * Format:
                 * Question | A | B | C | D | Answer | Difficulty
                 */
                String[] parts = line.split("\\|");
                if (parts.length < 7) {
                    continue;
                }

                String text = parts[0].trim();

                List<String> options = new ArrayList<>();
                for (int i = 1; i <= 4; i++) {
                    options.add(parts[i].trim());
                }

                char answer = parts[5].trim().toUpperCase().charAt(0);
                char difficulty = parts[6].trim().toUpperCase().charAt(0);

                Question q = new Question(text, options, answer, difficulty);

                // Group questions by difficulty
                switch (difficulty) {
                    case 'E' -> easy.add(q);
                    case 'M' -> medium.add(q);
                    case 'H' -> hard.add(q);
                }
            }
        }

        return selectBalancedQuestions(easy, medium, hard, selectedDifficulty);
    }

    // Picks exactly 10 questions based on selected difficulty
    private static List<Question> selectBalancedQuestions(
            List<Question> easy,
            List<Question> medium,
            List<Question> hard,
            char selectedDifficulty) {

        List<Question> result = new ArrayList<>();

        Collections.shuffle(easy);
        Collections.shuffle(medium);
        Collections.shuffle(hard);

        if (selectedDifficulty == 'E') {
            add(result, easy, 6);
            add(result, medium, 4);

        } else if (selectedDifficulty == 'M') {
            add(result, easy, 3);
            add(result, medium, 4);
            add(result, hard, 3);

        } else if (selectedDifficulty == 'H') {
            add(result, medium, 4);
            add(result, hard, 6);
        }

        // Final shuffle so order is unpredictable
        Collections.shuffle(result);
        return result;
    }

    // Safely adds up to 'count' questions from source list
    private static void add(List<Question> target,
                            List<Question> source,
                            int count) {

        for (int i = 0; i < count && i < source.size(); i++) {
            target.add(source.get(i));
        }
    }
}
