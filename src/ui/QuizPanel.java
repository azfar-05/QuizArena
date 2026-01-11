package ui;

import quiz.QuizManager;
import quiz.TimerThread;
import model.Question;
import data.ResultManager;
import data.ScoreRecord;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

public class QuizPanel extends JPanel {

    private boolean used5050 = false;
    private boolean usedTimeBoost = false;

    private final QuizManager quizManager;
    private final String playerName;
    private final String categoryName;
    private final ResultManager resultManager;

    private Question current;

    private final JButton[] optionButtons = new JButton[4];
    private JLabel questionLabel;
    private JLabel timerLabel;
    private JLabel progressLabel;
    private TimerThread timerThread;

    private int questionNumber = 0;

    private static final int QUESTION_TIME = 10;
    private static final int FIFTY_PENALTY_SECONDS = 2;
    private static final int TIMEBOOST_SECONDS = 5;

    public QuizPanel(QuizManager manager, String playerName, ResultManager resultManager, String categoryName) {
        this.quizManager = manager;
        this.playerName = playerName;
        this.resultManager = resultManager;
        this.categoryName = categoryName;

        setOpaque(false);
        buildUI();
        loadNextQuestion();
    }

    private void buildUI() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12,12,12,12);

        JPanel card = new JPanel(new BorderLayout(12,12));
        Theme.styleCard(card);
        card.setPreferredSize(new Dimension(780, 540));

        // TITLE
        JLabel title = new JLabel("Category: " + cleanCategory(categoryName), SwingConstants.CENTER);
        Theme.styleHeader(title);
        card.add(title, BorderLayout.NORTH);

        // CENTER: Progress + Question + Options
        JPanel center = new JPanel(new BorderLayout(12,12));
        center.setOpaque(false);

        // PROGRESS LABEL
        progressLabel = new JLabel("Question 0 / " + quizManager.totalQuestions(), SwingConstants.CENTER);
        progressLabel.setFont(Theme.BODY);
        progressLabel.setForeground(Theme.TEXT);
        center.add(progressLabel, BorderLayout.NORTH);

        // QUESTION PANEL (fixed height)
        JPanel questionPanel = new JPanel(new BorderLayout());
        questionPanel.setOpaque(false);
        questionPanel.setPreferredSize(new Dimension(0, 140));

        questionLabel = new JLabel("", SwingConstants.CENTER);
        questionLabel.setFont(Theme.HEADER);
        questionLabel.setForeground(Theme.TEXT);
        questionLabel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        questionPanel.add(questionLabel, BorderLayout.CENTER);

        center.add(questionPanel, BorderLayout.CENTER);

        // OPTIONS GRID
        JPanel optionsPanel = new JPanel(new GridLayout(2,2,12,12));
        optionsPanel.setOpaque(false);

        for (int i = 0; i < 4; i++) {
            JButton btn = new JButton();
            Theme.styleOptionButton(btn);
            final int idx = i;
            btn.addActionListener(e -> handleAnswer(idx));
            optionButtons[i] = btn;
            optionsPanel.add(btn);
        }

        center.add(optionsPanel, BorderLayout.SOUTH);

        card.add(center, BorderLayout.CENTER);

        // SOUTH: Timer center + Lifelines right
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);

        // TIMER
        timerLabel = new JLabel("Time: " + QUESTION_TIME, SwingConstants.CENTER);
        Theme.styleTimer(timerLabel);
        JPanel timerWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        timerWrap.setOpaque(false);
        timerWrap.add(timerLabel);
        south.add(timerWrap, BorderLayout.CENTER);

        // LIFELINES
        JPanel lifelines = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 6));
        lifelines.setOpaque(false);

        JButton fiftyBtn = new JButton("50-50");
        Theme.styleNeutralButton(fiftyBtn);
        JButton timeBtn = new JButton("+5 sec");
        Theme.styleNeutralButton(timeBtn);

        lifelines.add(fiftyBtn);
        lifelines.add(timeBtn);
        south.add(lifelines, BorderLayout.EAST);

        card.add(south, BorderLayout.SOUTH);
        add(card, gbc);

        // LIFELINE ACTIONS
        fiftyBtn.addActionListener(e -> use5050(fiftyBtn));
        timeBtn.addActionListener(e -> useTimeBoost(timeBtn));
    }

    private void loadNextQuestion() {

        if (timerThread != null) {
            timerThread.stopTimer();
            timerThread.interrupt();
            timerThread = null;
        }

        if (!quizManager.hasNext()) {
            showFinalScore();
            return;
        }

        current = quizManager.next();
        questionNumber++;

        progressLabel.setText("Question " + questionNumber + " / " + quizManager.totalQuestions());

        questionLabel.setText("<html><center>" + current.getText() + "</center></html>");

        List<String> opts = current.getOptions();
        for (int i = 0; i < 4; i++) {
            optionButtons[i].setText(opts.get(i));
            optionButtons[i].setEnabled(true);
            optionButtons[i].setBackground(new Color(30,32,36));
            optionButtons[i].setForeground(Theme.TEXT);
        }

        startTimer();
    }

    private void startTimer() {
        timerLabel.setText("Time: " + QUESTION_TIME);

        timerThread = new TimerThread(
                QUESTION_TIME,
                timerLabel,
                () -> {
                    for (JButton b : optionButtons) b.setEnabled(false);

                    new Timer(500, e -> loadNextQuestion()) {{
                        setRepeats(false);
                        start();
                    }};
                }
        );

        timerThread.start();
    }

    private void handleAnswer(int index) {

        if (timerThread != null) {
            timerThread.stopTimer();
            timerThread.interrupt();
            timerThread = null;
        }

        String chosen = switch(index) {
            case 0 -> "A";
            case 1 -> "B";
            case 2 -> "C";
            default -> "D";
        };

        boolean correct = quizManager.check(current, chosen);

        try {
            utils.SoundPlayer.play(correct ? "sounds/correct.wav" : "sounds/wrong.wav");
        } catch (Exception ignored) {}

        optionButtons[index].setBackground(correct ? Theme.SUCCESS : Theme.ERROR);
        for (JButton b : optionButtons) b.setEnabled(false);

        new Timer(650, e -> loadNextQuestion()) {{
            setRepeats(false);
            start();
        }};
    }

    private void use5050(JButton btn) {
        if (used5050) return;
        used5050 = true;

        if (timerThread != null) timerThread.reduceSeconds(FIFTY_PENALTY_SECONDS);

        int correctIdx = current.getCorrectIndex();
        List<Integer> wrong = current.getWrongIndexes();

        int removed = 0;
        for (int idx : wrong) {
            if (idx != correctIdx && removed < 2) {
                optionButtons[idx].setEnabled(false);
                optionButtons[idx].setText("...");
                removed++;
            }
        }

        btn.setEnabled(false);
    }

    private void useTimeBoost(JButton btn) {
        if (usedTimeBoost) return;
        usedTimeBoost = true;

        if (timerThread != null) timerThread.addSeconds(TIMEBOOST_SECONDS);

        btn.setEnabled(false);
    }

    private void showFinalScore() {
        int s = quizManager.getScore();
        int t = quizManager.totalQuestions();

        JOptionPane.showMessageDialog(this,
                "Quiz Finished!\n\nScore: " + s + " / " + t);

        try {
            resultManager.saveScore(new ScoreRecord(
                    playerName, s, t,
                    cleanCategory(categoryName),
                    LocalDateTime.now()
            ));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Saving error: " + e.getMessage());
        }

        MainFrame mf = (MainFrame) SwingUtilities.getWindowAncestor(this);
        mf.goBackToDashboard();
    }

    private String cleanCategory(String fileName) {
        return fileName.replace(".txt","").replace("_"," ");
    }
}
