package ui;

import javax.swing.*;
import java.awt.*;

public class SelectPlayerPanel extends JPanel {

    public JComboBox<String> playerDropdown;
    public JButton proceedBtn;
    public JButton backBtn;

    public SelectPlayerPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12,12,12,12);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        JPanel card = new JPanel(new GridLayout(5,1,12,12));
        Theme.styleCard(card);
        card.setPreferredSize(new Dimension(380, 320));

        JLabel title = new JLabel("Select Player", SwingConstants.CENTER);
        Theme.styleHeader(title);
        card.add(title);

        JLabel lbl = new JLabel("Choose a player");
        Theme.styleBody(lbl);
        card.add(lbl);

        playerDropdown = new JComboBox<>();
        Theme.styleComboBox(playerDropdown);
        card.add(playerDropdown);

        proceedBtn = new JButton("Proceed");
        backBtn = new JButton("Back");
        Theme.stylePrimaryButton(proceedBtn);
        Theme.styleSecondaryButton(backBtn);

        card.add(proceedBtn);
        card.add(backBtn);

        add(card, gbc);
    }
}
