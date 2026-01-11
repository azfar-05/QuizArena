package data;

import model.Player;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class PlayerManager {

    // File used to store player names
    private final Path file = Paths.get("players.txt");

    // Loads all players from file
    public List<Player> loadPlayers() throws IOException {
        List<Player> players = new ArrayList<>();

        // If file doesn't exist yet, just return empty list
        if (!Files.exists(file)) {
            return players;
        }

        for (String line : Files.readAllLines(file)) {
            line = line.trim();
            if (!line.isEmpty()) {
                players.add(new Player(line));
            }
        }

        return players;
    }

    // Adds a new player if not already present
    public boolean addPlayer(String name) throws IOException {
        name = name.trim();

        if (name.isEmpty()) {
            return false;
        }

        // Check for duplicates (case-insensitive)
        List<Player> existingPlayers = loadPlayers();
        for (Player p : existingPlayers) {
            if (p.getName().equalsIgnoreCase(name)) {
                return false;
            }
        }

        // Append new player to file
        try (BufferedWriter writer = Files.newBufferedWriter(
                file,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            writer.write(name);
            writer.newLine();
        }

        return true;
    }
}
