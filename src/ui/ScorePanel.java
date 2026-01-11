package ui;

import data.ResultManager;
import data.ScoreRecord;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class ScorePanel extends JPanel {

    private final ResultManager resultManager;

    private final JTable table;
    private final DefaultTableModel tableModel;

    private final CardLayout rightCardLayout = new CardLayout();
    private final JPanel rightCardArea = new JPanel(rightCardLayout);

    private final StatsPanel statsPanel = new StatsPanel();
    private final LeaderboardPanel leaderboardPanel = new LeaderboardPanel();
    private final JPanel emptyCard = new JPanel();

    private final JLabel sumGames = new JLabel("Games: 0");
    private final JLabel sumBest = new JLabel("Best: 0");
    private final JLabel sumAvg = new JLabel("Avg: 0");
    private final JLabel sumLast = new JLabel("Last Played: -");

    public ScorePanel(ResultManager rm) {
        this.resultManager = rm;

        setOpaque(false);
        setLayout(new BorderLayout(20,20));
        setBorder(BorderFactory.createEmptyBorder(20,20,20,20));

        JLabel title = new JLabel("Scores", SwingConstants.CENTER);
        Theme.styleHeader(title);

        JPanel titleWrap = new JPanel(new BorderLayout());
        titleWrap.setOpaque(false);
        titleWrap.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        titleWrap.add(title, BorderLayout.CENTER);

        add(titleWrap, BorderLayout.NORTH);

        // TABLE
        tableModel = new DefaultTableModel(new String[]{"Player","Games","Best","Avg","Last Played"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        Theme.styleTable(table);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = table.getSelectedRow();
                if (row < 0) return;
                expandPlayerAttempts(table.getValueAt(row, 0).toString());
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // RIGHT SIDEBAR
        emptyCard.setOpaque(false);
        emptyCard.add(new JLabel("Select → Stats or Leaderboard"));

        rightCardArea.setOpaque(false);
        rightCardArea.setPreferredSize(new Dimension(300, 0));
        rightCardArea.add(emptyCard, "EMPTY");
        rightCardArea.add(statsPanel, "STATS");
        rightCardArea.add(leaderboardPanel, "LEADER");
        add(rightCardArea, BorderLayout.EAST);

        // BOTTOM
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottom.setOpaque(false);

        JButton btnStats = new JButton("📊 Stats");
        Theme.styleSecondaryButton(btnStats);
        btnStats.addActionListener(e -> showStatsCard());

        JButton btnLeader = new JButton("🏆 Leaderboard");
        Theme.styleSecondaryButton(btnLeader);
        btnLeader.addActionListener(e -> showLeaderboardCard());

        JButton backBtn = new JButton("⟵ Back");
        Theme.styleSecondaryButton(backBtn);
        backBtn.addActionListener(e -> {
            MainFrame mf = (MainFrame) SwingUtilities.getWindowAncestor(this);
            mf.goBackToDashboard();
        });

        bottom.add(btnStats);
        bottom.add(btnLeader);
        bottom.add(backBtn);
        add(bottom, BorderLayout.SOUTH);

        loadSummaryTable();
    }

    private void loadSummaryTable() {
        try {
            List<ScoreRecord> all = resultManager.loadScores();
            Map<String,List<ScoreRecord>> grouped = new HashMap<>();
            for (ScoreRecord r : all) grouped.computeIfAbsent(r.getPlayerName(), k->new ArrayList<>()).add(r);

            tableModel.setRowCount(0);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

            for (String player : grouped.keySet()) {
                var list = grouped.get(player);
                int games = list.size();
                int best = list.stream().mapToInt(ScoreRecord::getScore).max().orElse(0);
                double avg = list.stream().mapToInt(ScoreRecord::getScore).average().orElse(0);
                ScoreRecord last = list.stream().max(Comparator.comparing(ScoreRecord::getTimestamp)).orElse(null);

                tableModel.addRow(new Object[]{
                        player, games, best, String.format("%.1f", avg),
                        last != null ? last.getTimestamp().format(fmt) : "-"
                });
            }

            updateSummaryCard(all);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading scores.");
        }
    }

    private void updateSummaryCard(List<ScoreRecord> all) {
        if (all == null || all.isEmpty()) {
            sumGames.setText("Games: 0");
            sumBest.setText("Best: 0");
            sumAvg.setText("Avg: 0");
            sumLast.setText("Last Played: -");
            return;
        }
        int best = all.stream().mapToInt(ScoreRecord::getScore).max().orElse(0);
        double avg = all.stream().mapToInt(ScoreRecord::getScore).average().orElse(0);
        ScoreRecord last = all.stream().max(Comparator.comparing(ScoreRecord::getTimestamp)).orElse(null);

        sumGames.setText("Games: " + all.size());
        sumBest.setText("Best: " + best);
        sumAvg.setText(String.format("Avg: %.1f", avg));
        sumLast.setText("Last Played: " + (last != null ? last.getTimestamp().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "-"));
    }

    private void expandPlayerAttempts(String playerName) {
        try {
            List<ScoreRecord> recs = resultManager.loadScoresForPlayer(playerName);

            JDialog dialog = new JDialog((Frame)null, "Attempts — " + playerName, true);
            dialog.setSize(600, 400);
            dialog.setLocationRelativeTo(null);

            DefaultTableModel model = new DefaultTableModel(new String[]{"Score","Total","Category","Date-Time"}, 0);
            JTable t = new JTable(model);
            Theme.styleTable(t);

            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            for (ScoreRecord r : recs) {
                model.addRow(new Object[]{ r.getScore(), r.getTotalQuestions(), r.getCategory(), r.getTimestamp().format(fmt) });
            }

            dialog.add(new JScrollPane(t));
            dialog.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading attempts.");
        }
    }

    private void showStatsCard() {
        try {
            List<ScoreRecord> all = resultManager.loadScores();
            statsPanel.updateStats(all);
            rightCardLayout.show(rightCardArea, "STATS");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error loading stats.");
        }
    }

    private void showLeaderboardCard() {
        try {
            List<ScoreRecord> all = resultManager.loadScores();
            leaderboardPanel.updateLeaderboard(all);
            rightCardLayout.show(rightCardArea, "LEADER");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error loading leaderboard.");
        }
    }

    // -------- inner panels --------

    private class StatsPanel extends JPanel {

        private final JLabel title = new JLabel("Stats", SwingConstants.CENTER);
        private final JPanel list = new JPanel();

        StatsPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(8,8));

            // Header
            Theme.styleHeader(title);
            add(title, BorderLayout.NORTH);

            // Container for stat rows
            list.setOpaque(false);
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

            JScrollPane scroll = new JScrollPane(list);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.setBorder(null);
            add(scroll, BorderLayout.CENTER);
        }

        void updateStats(List<ScoreRecord> recs) {
            list.removeAll();

            if (recs == null || recs.isEmpty()) {
                JLabel lbl = new JLabel("No data", SwingConstants.CENTER);
                Theme.styleBody(lbl);
                list.add(lbl);
                revalidate(); repaint();
                return;
            }

            int totalGames = recs.size();
            double avgScore = recs.stream().mapToInt(ScoreRecord::getScore).average().orElse(0);
            int bestScore = recs.stream().mapToInt(ScoreRecord::getScore).max().orElse(0);
            int worstScore = recs.stream().mapToInt(ScoreRecord::getScore).min().orElse(0);

            addRow("Games", String.valueOf(totalGames));
            addRow("Avg", String.format("%.1f", avgScore));
            addRow("Best", String.valueOf(bestScore));
            addRow("Worst", String.valueOf(worstScore));

            revalidate(); repaint();
        }

        private void addRow(String label, String value) {
            JLabel row = new JLabel(label + ": " + value);
            Theme.styleBody(row);
            row.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
            list.add(row);
        }
    }



    private class LeaderboardPanel extends JPanel {
        private final JPanel list = new JPanel();

        LeaderboardPanel() {
            setOpaque(false);
            setLayout(new BorderLayout(8,8));
            JLabel title = new JLabel("Leaderboard", SwingConstants.CENTER);
            Theme.styleHeader(title);
            add(title, BorderLayout.NORTH);

            list.setOpaque(false);
            list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
            JScrollPane scroll = new JScrollPane(list);
            scroll.getViewport().setOpaque(false);
            scroll.setOpaque(false);
            add(scroll, BorderLayout.CENTER);
        }

        void updateLeaderboard(List<ScoreRecord> recs) {
            list.removeAll();
            if (recs == null || recs.isEmpty()) {
                list.add(new JLabel("No data"));
                revalidate(); repaint(); return;
            }

            Map<String, List<ScoreRecord>> grouped = new HashMap<>();
            for (ScoreRecord r : recs) grouped.computeIfAbsent(r.getPlayerName(), k -> new ArrayList<>()).add(r);

            List<Map.Entry<String, Double>> averages = new ArrayList<>();
            for (var e : grouped.entrySet()) {
                double avg = e.getValue().stream().mapToInt(ScoreRecord::getScore).average().orElse(0);
                averages.add(Map.entry(e.getKey(), avg));
            }
            averages.sort((a,b)->Double.compare(b.getValue(), a.getValue()));

            int limit = Math.min(5, averages.size());
            for (int i=0;i<limit;i++) {
                var e = averages.get(i);
                JLabel lbl = new JLabel((i+1) + ". " + e.getKey() + " — Avg: " + String.format("%.1f", e.getValue()));
                Theme.styleBody(lbl);
                list.add(lbl);
            }
            revalidate(); repaint();
        }
    }
}
