package ui;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {

    public JButton addPlayerBtn;
    public JButton startQuizBtn;
    public JButton viewScoresBtn;

    public DashboardPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(12, 12, 12, 12);

        JPanel card = new JPanel();
        Theme.styleCard(card);
        card.setLayout(new GridLayout(4, 1, 18, 18));
        card.setPreferredSize(new Dimension(420, 420));

        JLabel title = new JLabel("QUIZ ARENA", SwingConstants.CENTER);
        Theme.styleTitle(title);
        card.add(title);

        addPlayerBtn = new JButton("Add Player");
        startQuizBtn = new JButton("Start Quiz");
        viewScoresBtn = new JButton("View Scores");

        Theme.stylePrimaryButton(addPlayerBtn);
        Theme.stylePrimaryButton(startQuizBtn);
        Theme.stylePrimaryButton(viewScoresBtn);

        card.add(addPlayerBtn);
        card.add(startQuizBtn);
        card.add(viewScoresBtn);

        add(card, gbc);
    }
}
