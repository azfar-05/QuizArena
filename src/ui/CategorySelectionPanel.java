package ui;

import javax.swing.*;
import java.awt.*;

public class CategorySelectionPanel extends JPanel {

    public JButton javaBtn;
    public JButton gkBtn;
    public JButton techBtn;
    public JButton riddlesBtn;
    public JButton backBtn;

    public CategorySelectionPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12,12,12,12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        JPanel card = new JPanel(new GridLayout(6,1,12,12));
        Theme.styleCard(card);
        card.setPreferredSize(new Dimension(420, 460));

        JLabel title = new JLabel("Choose a Category", SwingConstants.CENTER);
        Theme.styleHeader(title);
        card.add(title);

        javaBtn = new JButton("Java");
        gkBtn = new JButton("General Knowledge");
        techBtn = new JButton("Tech Trivia");
        riddlesBtn = new JButton("Riddles");
        backBtn = new JButton("Back");

        Theme.stylePrimaryButton(javaBtn);
        Theme.stylePrimaryButton(gkBtn);
        Theme.stylePrimaryButton(techBtn);
        Theme.stylePrimaryButton(riddlesBtn);
        Theme.styleSecondaryButton(backBtn);

        card.add(javaBtn);
        card.add(gkBtn);
        card.add(techBtn);
        card.add(riddlesBtn);
        card.add(backBtn);

        add(card, gbc);
    }
}
