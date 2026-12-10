
package GUI;

import Server.ChatServer;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;

public class ChatMessenger
{
    public static void main(String[] args)
    {
        try
        {
            // Start Chat Server
            ChatServer.StartServer();

            // Open Login Window
            SwingUtilities.invokeLater(() ->
            {
                new LoginFrame();
            });
        }
        catch(IOException Exception)
        {
            JOptionPane.showMessageDialog(
                null,
                "Unable to start Chat Server.\n"
                + Exception.getMessage(),
                "Server Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
