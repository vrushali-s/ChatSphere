
package Server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 * @author Vrushali Prakash Shinde
 */

public class ChatServer
{
    private static final int Port = 5000;

    public static Set<ClientHandler> Clients =
            ConcurrentHashMap.newKeySet();

    private static ServerSocket Server;

    // Start Server in Background
    public static synchronized void StartServer()
            throws IOException
    {
        if(Server != null && !Server.isClosed())
        {
            return;
        }

        Server = new ServerSocket(Port);

        System.out.println("Chat Server Started...");
        System.out.println("Waiting for clients...");

        Thread ServerThread = new Thread(() ->
        {
            try
            {
                while(!Server.isClosed())
                {
                    Socket Client = Server.accept();

                    System.out.println(
                        "Client Connected: " + Client.getInetAddress()
                    );

                    ClientHandler Handler =
                            new ClientHandler(Client);

                    Handler.start();
                }
            }
            catch(IOException Exception)
            {
                if(!Server.isClosed())
                {
                    System.out.println(
                        "Server Error: " + Exception.getMessage()
                    );
                }
            }
        });

        ServerThread.setDaemon(true);
        ServerThread.start();
    }

    // Register Client with Unique Username
    public static synchronized boolean RegisterClient(
        ClientHandler Handler, String UserName)
    {
        if(UserName == null || UserName.trim().isEmpty())
        {
            return false;
        }

        for(ClientHandler ExistingClient : Clients)
        {
            String ExistingUserName =
                    ExistingClient.GetUserName();

            if(ExistingUserName != null &&
               ExistingUserName.equalsIgnoreCase(UserName.trim()))
            {
                return false;
            }
        }

        Handler.SetUserName(UserName.trim());
        Clients.add(Handler);

        return true;
    }

    // Remove Disconnected Client
    public static void RemoveClient(ClientHandler Handler)
    {
        Clients.remove(Handler);
    }

    // Broadcast Message
    public static void BroadcastMessage(String Message)
    {
        for(ClientHandler Handler : Clients)
        {
            Handler.SendMessage(Message);
        }
    }

    // Send Private Message
    public static boolean SendPrivateMessage(
        ClientHandler Sender,
        String RecipientUserName,
        String Message)
    {
        for(ClientHandler Handler : Clients)
        {
            if(Handler.GetUserName().equalsIgnoreCase(
                    RecipientUserName))
            {
                Handler.SendMessage(
                    "[PRIVATE] From "
                    + Sender.GetUserName() + ": " + Message
                );

                Sender.SendMessage(
                    "[PRIVATE] To "
                    + Handler.GetUserName() + ": " + Message
                );

                return true;
            }
        }

        return false;
    }

    // Broadcast Online Users
    public static void BroadcastOnlineUsers()
    {
        StringBuilder UserList = new StringBuilder();

        UserList.append("ONLINE:");

        for(ClientHandler Handler : Clients)
        {
            UserList.append(" | ")
                    .append(Handler.GetUserName());
        }

        for(ClientHandler Handler : Clients)
        {
            Handler.SendMessage(UserList.toString());
        }
    }
}
