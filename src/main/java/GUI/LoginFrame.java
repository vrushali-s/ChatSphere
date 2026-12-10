
package GUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame
{
    private JLabel TitleLabel;
    private JLabel SubTitleLabel;
    private JLabel UserNameLabel;
    private JTextField UserNameField;
    private JButton ConnectButton;

    public LoginFrame()
    {
        setTitle("Chat Messenger");
        setSize(500, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel MainPanel = new JPanel();
        MainPanel.setLayout(new BorderLayout(15, 15));
        MainPanel.setBackground(new Color(240, 244, 250));
        MainPanel.setBorder(new EmptyBorder(30, 40, 30, 40));

        // Title Section
        JPanel TitlePanel = new JPanel(new GridLayout(2, 1, 5, 5));
        TitlePanel.setOpaque(false);

        TitleLabel = new JLabel("CHAT MESSENGER", JLabel.CENTER);

        TitleLabel.setFont(new Font("Arial", Font.BOLD, 26));

        TitleLabel.setForeground(new Color(35, 65, 110));

        SubTitleLabel = new JLabel("Connect. Communicate. Share.", JLabel.CENTER);

        SubTitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        SubTitleLabel.setForeground(new Color(100, 110, 125));

        TitlePanel.add(TitleLabel);
        TitlePanel.add(SubTitleLabel);

        // Form Section
        JPanel FormPanel = new JPanel(new GridLayout(2, 1, 8, 8));

        FormPanel.setOpaque(false);

        UserNameLabel = new JLabel("Username");

        UserNameLabel.setFont(new Font("Arial", Font.BOLD, 16));

        UserNameLabel.setForeground(new Color(45, 55, 75));

        UserNameField = new JTextField();
        UserNameField.setFont(new Font("Arial", Font.PLAIN, 16));

        UserNameField.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(190, 200, 215)),
                new EmptyBorder(8, 10, 8, 10)
            )
        );

        FormPanel.add(UserNameLabel);
        FormPanel.add(UserNameField);

        // Button Section
        ConnectButton = new JButton("Connect");
        
        ConnectButton.addActionListener(e ->
        {
            String UserName = UserNameField.getText().trim();

            if(UserName.isEmpty())
            {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter your username.",
                    "Username Required",
                    JOptionPane.WARNING_MESSAGE
                );
            }
            else
            {
                new ChatFrame(UserName);
                dispose();
            }
        });

        ConnectButton.setFont(new Font("Arial", Font.BOLD, 15));

        ConnectButton.setForeground(Color.WHITE);
        ConnectButton.setBackground(new Color(45, 105, 190));

        ConnectButton.setFocusPainted(false);
        ConnectButton.setBorderPainted(false);
        ConnectButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        ConnectButton.setPreferredSize(new Dimension(140, 42));

        JPanel ButtonPanel = new JPanel();
        ButtonPanel.setOpaque(false);
        ButtonPanel.add(ConnectButton);

        // Add Components
        MainPanel.add(TitlePanel, BorderLayout.NORTH);
        MainPanel.add(FormPanel, BorderLayout.CENTER);
        MainPanel.add(ButtonPanel, BorderLayout.SOUTH);

        add(MainPanel);

        setVisible(true);
    }

    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(() ->
        {
            new LoginFrame();
        });
    }
}
