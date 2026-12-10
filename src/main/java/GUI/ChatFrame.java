
package GUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import client.ChatClient;

public class ChatFrame extends JFrame
{
    private JLabel TitleLabel;
    private JLabel UserNameLabel;
    private JLabel OnlineTitleLabel;

    private JTextPane MessageArea;
    private JTextField MessageField;
    private JButton SendButton;
    private JButton NewUserButton;

    private JList<String> OnlineUsersList;
    private DefaultListModel<String> OnlineUsersModel;

    private ChatClient Client;
    private boolean LoginRejected = false;

    private String CurrentUserName;

    private final Color MainBackground =
            new Color(240, 244, 250);

    private final Color HeaderColor =
            new Color(35, 75, 120);

    private final Color SentMessageColor =
            new Color(220, 238, 255);

    private final Color ReceivedMessageColor =
            new Color(255, 255, 255);

    private final Color PrivateMessageColor =
            new Color(238, 230, 255);

    public ChatFrame(String UserName)
    {
        CurrentUserName = UserName;

        setTitle("Chat Messenger");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        addWindowListener(new WindowAdapter()
        {
            @Override
            public void windowClosing(WindowEvent Event)
            {
                CloseConnection();
                dispose();
            }
        });

        // Main Panel
        JPanel MainPanel = new JPanel(new BorderLayout(12, 12));
        MainPanel.setBackground(MainBackground);
        MainPanel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Header Panel
        JPanel HeaderPanel = new JPanel(new BorderLayout());
        HeaderPanel.setBackground(HeaderColor);
        HeaderPanel.setBorder(new EmptyBorder(18, 22, 18, 22));

        TitleLabel = new JLabel("CHAT MESSENGER");
        TitleLabel.setFont(new Font("Arial", Font.BOLD, 23));
        TitleLabel.setForeground(Color.WHITE);

        UserNameLabel = new JLabel("Welcome, " + UserName);
        UserNameLabel.setFont(new Font("Arial", Font.PLAIN, 15));
        UserNameLabel.setForeground(Color.WHITE);

        // New User Button
        NewUserButton = new JButton("New User");
        NewUserButton.setFont(new Font("Arial", Font.BOLD, 12));
        NewUserButton.setForeground(HeaderColor);
        NewUserButton.setBackground(Color.WHITE);
        NewUserButton.setFocusPainted(false);
        NewUserButton.setBorderPainted(false);
        NewUserButton.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );
        NewUserButton.setPreferredSize(
            new Dimension(100, 32)
        );

        // Header Right Panel
        JPanel HeaderRightPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 12, 0)
        );

        HeaderRightPanel.setOpaque(false);
        HeaderRightPanel.add(UserNameLabel);
        HeaderRightPanel.add(NewUserButton);

        HeaderPanel.add(TitleLabel, BorderLayout.WEST);
        HeaderPanel.add(HeaderRightPanel, BorderLayout.EAST);

        // Open Another Login Window
        NewUserButton.addActionListener(Event ->
        {
            new LoginFrame();
        });

        // Chat Message Area
        MessageArea = new JTextPane();
        MessageArea.setEditable(false);
        MessageArea.setBackground(new Color(247, 249, 252));
        MessageArea.setBorder(new EmptyBorder(15, 15, 15, 15));

        JScrollPane ScrollPane = new JScrollPane(MessageArea);
        ScrollPane.setBorder(
            BorderFactory.createLineBorder(
                new Color(215, 223, 235)
            )
        );

        // Online Users Panel
        JPanel OnlinePanel = new JPanel(new BorderLayout(8, 12));
        OnlinePanel.setBackground(Color.WHITE);
        OnlinePanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        OnlinePanel.setPreferredSize(new Dimension(185, 0));

        OnlineTitleLabel = new JLabel("ONLINE USERS (0)");
        OnlineTitleLabel.setFont(
            new Font("Arial", Font.BOLD, 14)
        );
        OnlineTitleLabel.setForeground(HeaderColor);

        OnlineUsersModel = new DefaultListModel<>();

        OnlineUsersList = new JList<>(OnlineUsersModel);
        OnlineUsersList.setFont(
            new Font("Arial", Font.PLAIN, 14)
        );
        OnlineUsersList.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );
        OnlineUsersList.setFixedCellHeight(32);
        OnlineUsersList.setBackground(Color.WHITE);

        JScrollPane UsersScrollPane =
                new JScrollPane(OnlineUsersList);

        UsersScrollPane.setBorder(
            BorderFactory.createLineBorder(
                new Color(225, 230, 238)
            )
        );

        JLabel InstructionLabel = new JLabel(
            "<html><center>Double-click a user<br>"
            + "to send a private message</center></html>"
        );

        InstructionLabel.setFont(
            new Font("Arial", Font.PLAIN, 11)
        );
        InstructionLabel.setForeground(Color.GRAY);

        OnlinePanel.add(OnlineTitleLabel, BorderLayout.NORTH);
        OnlinePanel.add(UsersScrollPane, BorderLayout.CENTER);
        OnlinePanel.add(InstructionLabel, BorderLayout.SOUTH);

        // Double-click for Private Message
        OnlineUsersList.addMouseListener(new MouseAdapter()
        {
            @Override
            public void mouseClicked(MouseEvent Event)
            {
                if(Event.getClickCount() == 2)
                {
                    String SelectedUser =
                            OnlineUsersList.getSelectedValue();

                    if(SelectedUser != null)
                    {
                        MessageField.setText(
                            "/msg " + SelectedUser + " "
                        );

                        MessageField.requestFocus();
                        MessageField.setCaretPosition(
                            MessageField.getText().length()
                        );
                    }
                }
            }
        });

        // Message Input Panel
        JPanel InputPanel = new JPanel(new BorderLayout(10, 0));
        InputPanel.setBackground(MainBackground);
        InputPanel.setBorder(new EmptyBorder(5, 0, 0, 0));

        MessageField = new JTextField();
        MessageField.setFont(
            new Font("Arial", Font.PLAIN, 15)
        );

        MessageField.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(190, 200, 215)
                ),
                new EmptyBorder(12, 12, 12, 12)
            )
        );

        SendButton = new JButton("Send");
        SendButton.setFont(
            new Font("Arial", Font.BOLD, 14)
        );
        SendButton.setForeground(Color.WHITE);
        SendButton.setBackground(
            new Color(45, 105, 190)
        );
        SendButton.setFocusPainted(false);
        SendButton.setBorderPainted(false);
        SendButton.setPreferredSize(
            new Dimension(105, 45)
        );

        SendButton.addActionListener(e -> SendMessage());
        MessageField.addActionListener(e -> SendMessage());

        InputPanel.add(MessageField, BorderLayout.CENTER);
        InputPanel.add(SendButton, BorderLayout.EAST);

        // Chat Panel
        JPanel ChatPanel = new JPanel(new BorderLayout(10, 10));
        ChatPanel.setOpaque(false);

        ChatPanel.add(ScrollPane, BorderLayout.CENTER);
        ChatPanel.add(InputPanel, BorderLayout.SOUTH);

        // Add Components
        MainPanel.add(HeaderPanel, BorderLayout.NORTH);
        MainPanel.add(ChatPanel, BorderLayout.CENTER);
        MainPanel.add(OnlinePanel, BorderLayout.EAST);

        add(MainPanel);

        ConnectToServer(UserName);

        if(!LoginRejected)
        {
            setVisible(true);
        }
    }

    // Send Message
    private void SendMessage()
    {
        String Message = MessageField.getText().trim();

        if(Message.isEmpty())
        {
            return;
        }

        if(Message.length() > 500 &&
           !Message.regionMatches(true, 0, "/msg", 0, 4))
        {
            JOptionPane.showMessageDialog(
                this,
                "Message cannot exceed 500 characters.",
                "Message Too Long",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if(Message.regionMatches(true, 0, "/msg", 0, 4))
        {
            String[] Parts = Message.split("\\s+", 3);

            if(Parts.length < 3 ||
               !Parts[0].equalsIgnoreCase("/msg"))
            {
                JOptionPane.showMessageDialog(
                    this,
                    "Use: /msg Username Message",
                    "Invalid Command",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if(Parts[2].length() > 500)
            {
                JOptionPane.showMessageDialog(
                    this,
                    "Message cannot exceed 500 characters.",
                    "Message Too Long",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if(Client != null)
            {
                Client.SendMessage(Message);
                MessageField.setText("");
            }

            return;
        }

        if(Client != null)
        {
            Client.SendMessage(
                CurrentUserName + " : " + Message
            );

            MessageField.setText("");
        }
    }

    // Connect to Server
    private void ConnectToServer(String UserName)
    {
        try
        {
            Client = new ChatClient(
                "localhost", 5000, UserName
            );

            Client.StartReceiving(Message ->
            {
                SwingUtilities.invokeLater(() ->
                {
                    if(Message.startsWith("ERROR:"))
                    {
                        LoginRejected = true;

                        JOptionPane.showMessageDialog(
                            this,
                            Message.replace("ERROR:", "").trim(),
                            "Login Failed",
                            JOptionPane.ERROR_MESSAGE
                        );

                        CloseConnection();
                        dispose();
                        new LoginFrame();

                        return;
                    }

                    if(Message.startsWith("ONLINE:"))
                    {
                        UpdateOnlineUsers(Message);
                    }
                    else if(Message.startsWith("CHAT_ERROR:"))
                    {
                        AppendChatMessage(
                            "[ SYSTEM ] "
                            + Message.replace("CHAT_ERROR:", "").trim(),
                            "SYSTEM"
                        );
                    }
                    else if(Message.endsWith(" joined the chat."))
                    {
                        AppendChatMessage(
                            Message, "SYSTEM"
                        );
                    }
                    else if(Message.endsWith(" left the chat."))
                    {
                        AppendChatMessage(
                            Message, "SYSTEM"
                        );
                    }
                    else if(Message.startsWith("[PRIVATE]"))
                    {
                        AppendChatMessage(
                            Message, "PRIVATE"
                        );
                    }
                    else
                    {
                        if(Message.startsWith(CurrentUserName + " : "))
                        {
                            AppendChatMessage(
                                Message, "SENT"
                            );
                        }
                        else
                        {
                            AppendChatMessage(
                                Message, "RECEIVED"
                            );
                        }
                    }
                });
            });

            AppendChatMessage(
                "Connected to Chat Server!", "SYSTEM"
            );
        }
        catch(IOException Exception)
        {
            JOptionPane.showMessageDialog(
                this,
                "Unable to connect to Chat Server.\n"
                + Exception.getMessage(),
                "Connection Error",
                JOptionPane.ERROR_MESSAGE
            );

            dispose();
            new LoginFrame();
        }
    }

    // Display Styled Messages
    private void AppendChatMessage(
        String Message, String MessageType)
    {
        StyledDocument Document =
                MessageArea.getStyledDocument();

        SimpleAttributeSet Style =
                new SimpleAttributeSet();

        StyleConstants.setFontFamily(Style, "Arial");
        StyleConstants.setFontSize(Style, 14);

        StyleConstants.setSpaceAbove(Style, 7);
        StyleConstants.setSpaceBelow(Style, 7);

        if(MessageType.equals("SENT"))
        {
            StyleConstants.setAlignment(
                Style, StyleConstants.ALIGN_RIGHT
            );

            StyleConstants.setBackground(
                Style, SentMessageColor
            );

            StyleConstants.setForeground(
                Style, new Color(25, 65, 115)
            );

            StyleConstants.setBold(Style, true);
        }
        else if(MessageType.equals("RECEIVED"))
        {
            StyleConstants.setAlignment(
                Style, StyleConstants.ALIGN_LEFT
            );

            StyleConstants.setBackground(
                Style, ReceivedMessageColor
            );

            StyleConstants.setForeground(
                Style, new Color(45, 55, 70)
            );
        }
        else if(MessageType.equals("PRIVATE"))
        {
            StyleConstants.setAlignment(
                Style, StyleConstants.ALIGN_LEFT
            );

            StyleConstants.setBackground(
                Style, PrivateMessageColor
            );

            StyleConstants.setForeground(
                Style, new Color(95, 55, 145)
            );

            StyleConstants.setBold(Style, true);
        }
        else
        {
            StyleConstants.setAlignment(
                Style, StyleConstants.ALIGN_CENTER
            );

            StyleConstants.setForeground(
                Style, new Color(110, 120, 135)
            );

            StyleConstants.setFontSize(Style, 12);
            StyleConstants.setItalic(Style, true);
        }

        try
        {
            int Position = Document.getLength();

            Document.insertString(
                Position, Message + "\n", Style
            );

            Document.setParagraphAttributes(
                Position,
                Message.length() + 1,
                Style,
                false
            );

            MessageArea.setCaretPosition(
                Document.getLength()
            );
        }
        catch(BadLocationException Exception)
        {
            System.out.println(
                "Error displaying message."
            );
        }
    }

    // Update Online Users
    private void UpdateOnlineUsers(String Message)
    {
        OnlineUsersModel.clear();

        String UserList = Message.substring(
            "ONLINE:".length()
        );

        String[] Users = UserList.split("\\|");

        for(String User : Users)
        {
            String Name = User.trim();

            if(!Name.isEmpty())
            {
                OnlineUsersModel.addElement(Name);
            }
        }

        OnlineTitleLabel.setText(
            "ONLINE USERS (" + OnlineUsersModel.size() + ")"
        );
    }

    // Close Connection
    private void CloseConnection()
    {
        try
        {
            if(Client != null)
            {
                Client.CloseConnection();
            }
        }
        catch(IOException Exception)
        {
            System.out.println(
                "Error closing connection: "
                + Exception.getMessage()
            );
        }
    }
}
