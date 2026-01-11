package data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScoreRecord {

    // Basic score details
    private String playerName;
    private int score;
    private int totalQuestions;
    private String category;
    private LocalDateTime timestamp;

    public ScoreRecord(String playerName,
                       int score,
                       int totalQuestions,
                       String category,
                       LocalDateTime timestamp) {

        this.playerName = playerName;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.category = category;
        this.timestamp = timestamp;
    }

    // Getters used by UI and ResultManager
    public String getPlayerName() {
        return playerName;
    }

    public int getScore() {
        return score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public String getCategory() {
        return category;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    // Converts score data into a single line for file storage
    public String toFileLine() {
        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        return String.format(
                "%s|%d|%d|%s|%s",
                playerName,
                score,
                totalQuestions,
                category,
                timestamp.format(formatter)
        );
    }

    // Creates a ScoreRecord object from a saved file line
    public static ScoreRecord fromFileLine(String line) {
        String[] parts = line.split("\\|");

        if (parts.length != 5) {
            throw new IllegalArgumentException("Invalid score entry: " + line);
        }

        String name = parts[0];
        int score = Integer.parseInt(parts[1]);
        int total = Integer.parseInt(parts[2]);
        String category = parts[3];

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        LocalDateTime timestamp =
                LocalDateTime.parse(parts[4], formatter);

        return new ScoreRecord(name, score, total, category, timestamp);
    }
}
