package ui;

import javax.swing.*;
import java.awt.*;

public class DifficultySelectionPanel extends JPanel {

    public JButton easyBtn = new JButton("Easy");
    public JButton mediumBtn = new JButton("Medium");
    public JButton hardBtn = new JButton("Hard");
    public JButton backBtn = new JButton("Back");

    public DifficultySelectionPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12,12,12,12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        JPanel card = new JPanel(new GridLayout(5,1,12,12));
        Theme.styleCard(card);
        card.setPreferredSize(new Dimension(420, 460));

        JLabel title = new JLabel("Select Difficulty", SwingConstants.CENTER);
        Theme.styleHeader(title);
        card.add(title);

        Theme.stylePrimaryButton(easyBtn);
        Theme.stylePrimaryButton(mediumBtn);
        Theme.stylePrimaryButton(hardBtn);
        Theme.styleSecondaryButton(backBtn);

        card.add(easyBtn);
        card.add(mediumBtn);
        card.add(hardBtn);
        card.add(backBtn);

        add(card, gbc);
    }
}
