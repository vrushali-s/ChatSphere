
package Server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler extends Thread
{
    private Socket Client;
    private BufferedReader Input;
    private PrintWriter Output;
    private String UserName;

    private boolean Registered = false;

    public ClientHandler(Socket Client)
    {
        this.Client = Client;
    }

    @Override
    public void run()
    {
        try
        {
            Input = new BufferedReader(
                new InputStreamReader(Client.getInputStream())
            );

            Output = new PrintWriter(
                Client.getOutputStream(), true
            );

            String RequestedUserName = Input.readLine();

            // Validate and register username
            if(!ChatServer.RegisterClient(this, RequestedUserName))
            {
                SendMessage(
                    "ERROR: Username already exists or is invalid."
                );

                return;
            }

            Registered = true;

            ChatServer.BroadcastMessage(
                UserName + " joined the chat."
            );

            ChatServer.BroadcastOnlineUsers();

            System.out.println(UserName + " joined the chat.");

            String Message;

            while((Message = Input.readLine()) != null)
            {
                System.out.println("Received: " + Message);

                // Handle private message command
                if(Message.regionMatches(true, 0, "/msg", 0, 4))
                {
                    ProcessPrivateMessage(Message);
                }
                else
                {
                    // Broadcast normal group message
                    ChatServer.BroadcastMessage(Message);
                }
            }
        }
        catch(IOException Exception)
        {
            System.out.println("Client Disconnected.");
        }
        finally
        {
            if(Registered)
            {
                ChatServer.RemoveClient(this);

                ChatServer.BroadcastOnlineUsers();

                ChatServer.BroadcastMessage(
                    UserName + " left the chat."
                );

                System.out.println(UserName + " left the chat.");
            }

            try
            {
                if(Client != null && !Client.isClosed())
                {
                    Client.close();
                }
            }
            catch(IOException Exception)
            {
                System.out.println("Error closing connection.");
            }
        }
    }

    // Process private message command
    private void ProcessPrivateMessage(String Message)
    {
        if(Message.length() <= 4 ||
           Message.charAt(4) != ' ')
        {
            SendMessage(
                "CHAT_ERROR: Usage: /msg Username Message"
            );

            return;
        }

        String CommandContent = Message.substring(5).trim();

        String[] Parts = CommandContent.split("\\s+", 2);

        if(Parts.length < 2 || Parts[1].trim().isEmpty())
        {
            SendMessage(
                "CHAT_ERROR: Usage: /msg Username Message"
            );

            return;
        }

        String RecipientUserName = Parts[0];
        String PrivateMessage = Parts[1].trim();

        if(PrivateMessage.length() > 500)
        {
            SendMessage(
                "CHAT_ERROR: Message cannot exceed 500 characters."
            );

            return;
        }

        boolean Delivered = ChatServer.SendPrivateMessage(
            this,
            RecipientUserName,
            PrivateMessage
        );

        if(!Delivered)
        {
            SendMessage(
                "CHAT_ERROR: User "
                + RecipientUserName + " is not online."
            );
        }
    }

    // Send message to client
    public void SendMessage(String Message)
    {
        if(Output != null)
        {
            Output.println(Message);
        }
    }

    public String GetUserName()
    {
        return UserName;
    }

    public void SetUserName(String UserName)
    {
        this.UserName = UserName;
    }
}
