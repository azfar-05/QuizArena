package model;

public class Player {

    // Stores the player's name
    private String name;

    public Player(String name) {
        this.name = name;
    }

    // Used when displaying player names in UI
    public String getName() {
        return name;
    }

    // Makes sure player name shows correctly in dropdowns
    @Override
    public String toString() {
        return name;
    }
}
