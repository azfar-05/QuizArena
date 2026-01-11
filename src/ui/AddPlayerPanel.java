package ui;

import javax.swing.*;
import java.awt.*;

public class AddPlayerPanel extends JPanel {

    public JTextField nameField;
    public JButton saveBtn;
    public JButton backBtn;

    public AddPlayerPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12,12,12,12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        JPanel card = new JPanel(new GridLayout(5,1,12,12));
        Theme.styleCard(card);
        card.setPreferredSize(new Dimension(380, 320));

        JLabel title = new JLabel("Add New Player", SwingConstants.CENTER);
        Theme.styleHeader(title);
        card.add(title);

        JLabel nameLabel = new JLabel("Player Name");
        Theme.styleBody(nameLabel);
        card.add(nameLabel);

        nameField = new JTextField();
        Theme.styleTextField(nameField);
        card.add(nameField);

        saveBtn = new JButton("Save");
        backBtn = new JButton("Back");
        Theme.stylePrimaryButton(saveBtn);
        Theme.styleSecondaryButton(backBtn);

        card.add(saveBtn);
        card.add(backBtn);

        add(card, gbc);
    }
}
