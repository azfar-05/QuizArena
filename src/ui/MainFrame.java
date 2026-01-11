package ui;

import data.PlayerManager;
import data.QuestionLoader;
import data.ResultManager;
import model.Player;
import model.Question;
import quiz.QuizManager;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.util.List;

public class MainFrame extends JFrame {

    // CardLayout to switch between different screens
    private final CardLayout cards = new CardLayout();
    private final JPanel cardContainer = new JPanel(cards);

    // UI screens
    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final AddPlayerPanel addPlayerPanel = new AddPlayerPanel();
    private final SelectPlayerPanel selectPlayerPanel = new SelectPlayerPanel();
    private final CategorySelectionPanel categoryPanel = new CategorySelectionPanel();
    private final DifficultySelectionPanel difficultyPanel = new DifficultySelectionPanel();

    private ScorePanel scorePanel;

    // Handles player data and results
    private final PlayerManager playerManager = new PlayerManager();
    private final ResultManager resultManager = new ResultManager();

    // Stores current selections during quiz flow
    private String currentPlayer = "";
    private String selectedCategoryFile = "";

    public MainFrame() {
        super("Quiz Game");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 650);
        setLocationRelativeTo(null);

        // Root panel with custom theme
        JPanel root = Theme.createBackgroundPanel();
        root.setLayout(new BorderLayout());
        root.add(cardContainer, BorderLayout.CENTER);
        cardContainer.setOpaque(false);

        initCards();
        wireButtons();

        setContentPane(root);
    }

    // Register all screens with CardLayout
    private void initCards() {
        cardContainer.add(wrapWithCard(dashboardPanel), "DASHBOARD");
        cardContainer.add(wrapWithCard(addPlayerPanel), "ADD_PLAYER");
        cardContainer.add(wrapWithCard(selectPlayerPanel), "SELECT_PLAYER");
        cardContainer.add(wrapWithCard(categoryPanel), "CATEGORY");
        cardContainer.add(wrapWithCard(difficultyPanel), "DIFFICULTY");
    }

    // Wraps each screen in a styled card panel
    private JPanel wrapWithCard(JComponent panel) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);

        JPanel card = new JPanel(new BorderLayout());
        Theme.styleCard(card);
        card.add(panel, BorderLayout.CENTER);

        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        wrapper.add(card, BorderLayout.CENTER);

        return wrapper;
    }

    // Connects all button actions across screens
    private void wireButtons() {

        // Dashboard actions
        dashboardPanel.addPlayerBtn.addActionListener(e -> showCard("ADD_PLAYER"));

        dashboardPanel.startQuizBtn.addActionListener(e -> {
            refreshSelectPlayerDropdown();
            showCard("SELECT_PLAYER");
        });

        dashboardPanel.viewScoresBtn.addActionListener(e -> openScorePanel());

        // Add Player screen
        addPlayerPanel.saveBtn.addActionListener(e -> {
            String name = addPlayerPanel.nameField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a valid name.");
                return;
            }

            try {
                boolean added = playerManager.addPlayer(name);

                if (!added) {
                    JOptionPane.showMessageDialog(this, "Player already exists.");
                } else {
                    JOptionPane.showMessageDialog(this, "Player added successfully.");
                    addPlayerPanel.nameField.setText("");
                    refreshSelectPlayerDropdown();
                }

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving player: " + ex.getMessage());
            }
        });

        addPlayerPanel.backBtn.addActionListener(e -> showCard("DASHBOARD"));

        // Player selection
        selectPlayerPanel.backBtn.addActionListener(e -> showCard("DASHBOARD"));

        selectPlayerPanel.proceedBtn.addActionListener(e -> {
            Object selected = selectPlayerPanel.playerDropdown.getSelectedItem();

            if (selected == null || selected.toString().equals("— Select Player —")) {
                JOptionPane.showMessageDialog(this, "Please select a player.");
                return;
            }

            currentPlayer = selected.toString();
            showCard("CATEGORY");
        });

        // Category selection → Difficulty selection
        categoryPanel.javaBtn.addActionListener(e -> {
            selectedCategoryFile = "java.txt";
            showCard("DIFFICULTY");
        });

        categoryPanel.gkBtn.addActionListener(e -> {
            selectedCategoryFile = "gk.txt";
            showCard("DIFFICULTY");
        });

        categoryPanel.techBtn.addActionListener(e -> {
            selectedCategoryFile = "tech.txt";
            showCard("DIFFICULTY");
        });

        categoryPanel.riddlesBtn.addActionListener(e -> {
            selectedCategoryFile = "riddles.txt";
            showCard("DIFFICULTY");
        });

        categoryPanel.backBtn.addActionListener(e -> showCard("SELECT_PLAYER"));

        // Difficulty selection → Start quiz
        difficultyPanel.easyBtn.addActionListener(
                e -> openQuizFor(selectedCategoryFile, 'E')
        );

        difficultyPanel.mediumBtn.addActionListener(
                e -> openQuizFor(selectedCategoryFile, 'M')
        );

        difficultyPanel.hardBtn.addActionListener(
                e -> openQuizFor(selectedCategoryFile, 'H')
        );

        difficultyPanel.backBtn.addActionListener(e -> showCard("CATEGORY"));
    }

    // Loads questions and opens quiz screen
    private void openQuizFor(String categoryFile, char difficulty) {
        try {
            List<Question> questions =
                    QuestionLoader.loadCategory(categoryFile, difficulty);

            QuizManager manager = new QuizManager(questions);

            QuizPanel quizPanel = new QuizPanel(
                    manager,
                    currentPlayer,
                    resultManager,
                    categoryFile
            );

            cardContainer.add(wrapWithCard(quizPanel), "QUIZ");
            showCard("QUIZ");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to load questions: " + ex.getMessage()
            );
        }
    }

    // Returns to dashboard after quiz completion
    public void goBackToDashboard() {
        showCard("DASHBOARD");
    }

    // Reloads players into dropdown
    private void refreshSelectPlayerDropdown() {
        try {
            List<Player> players = playerManager.loadPlayers();
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();

            model.addElement("— Select Player —");
            for (Player p : players) {
                model.addElement(p.getName());
            }

            selectPlayerPanel.playerDropdown.setModel(model);

        } catch (IOException e) {
            selectPlayerPanel.playerDropdown.setModel(new DefaultComboBoxModel<>());
        }
    }

    // Opens score history screen
    private void openScorePanel() {
        scorePanel = new ScorePanel(resultManager);
        cardContainer.add(wrapWithCard(scorePanel), "SCORES");
        showCard("SCORES");
    }

    // Utility method to switch screens
    private void showCard(String name) {
        cards.show(cardContainer, name);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(
                        UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception ignored) {}

            new MainFrame().setVisible(true);
        });
    }
}
