package data;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ResultManager {

    // File where quiz scores are stored
    private final Path file = Paths.get("scores.txt");

    // Appends a single score entry to the file
    public synchronized void saveScore(ScoreRecord record) throws IOException {
        Files.write(
                file,
                (record.toFileLine() + System.lineSeparator()).getBytes(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }

    // Loads all saved scores
    public List<ScoreRecord> loadScores() throws IOException {
        List<ScoreRecord> scores = new ArrayList<>();

        // If file doesn't exist yet, return empty list
        if (!Files.exists(file)) {
            return scores;
        }

        for (String line : Files.readAllLines(file)) {
            if (line.trim().isEmpty()) {
                continue;
            }

            try {
                scores.add(ScoreRecord.fromFileLine(line));
            } catch (Exception e) {
                // Ignore malformed entries instead of crashing
                System.err.println("Skipping invalid score entry: " + line);
            }
        }

        return scores;
    }

    // Returns only the scores of a specific player
    public List<ScoreRecord> loadScoresForPlayer(String playerName) throws IOException {
        List<ScoreRecord> allScores = loadScores();
        List<ScoreRecord> playerScores = new ArrayList<>();

        for (ScoreRecord record : allScores) {
            if (record.getPlayerName().equalsIgnoreCase(playerName)) {
                playerScores.add(record);
            }
        }

        return playerScores;
    }
}
