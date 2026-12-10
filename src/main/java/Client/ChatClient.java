
package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.function.Consumer;

public class ChatClient
{
    private Socket ClientSocket;
    private PrintWriter Output;
    private BufferedReader Input;
    private BufferedReader Keyboard;
    private String UserName;

    // Constructor for console application
    public ChatClient(String Host, int Port) throws IOException
    {
        ConnectToServer(Host, Port);

        Keyboard = new BufferedReader(
            new InputStreamReader(System.in)
        );

        System.out.print("Enter your username : ");
        UserName = Keyboard.readLine();

        Output.println(UserName);
    }

    // Constructor for GUI application
    public ChatClient(String Host, int Port, String UserName)
        throws IOException
    {
        ConnectToServer(Host, Port);

        this.UserName = UserName;
        Output.println(UserName);
    }

    // Connect to server
    private void ConnectToServer(String Host, int Port)
        throws IOException
    {
        ClientSocket = new Socket(Host, Port);

        Output = new PrintWriter(
            ClientSocket.getOutputStream(), true
        );

        Input = new BufferedReader(
            new InputStreamReader(ClientSocket.getInputStream())
        );
    }

    // Send message
    public void SendMessage(String Message)
    {
        if(Output != null && !ClientSocket.isClosed())
        {
            Output.println(Message);
        }
    }

    // Receive messages for GUI
    public void StartReceiving(Consumer<String> MessageHandler)
    {
        Thread Receiver = new Thread(() ->
        {
            try
            {
                String Message;

                while((Message = Input.readLine()) != null)
                {
                    MessageHandler.accept(Message);
                }
            }
            catch(IOException Exception)
            {
                MessageHandler.accept("Connection closed.");
            }
        });

        Receiver.setDaemon(true);
        Receiver.start();
    }

    // Receive messages for console
    public void StartReceiving()
    {
        Thread Receiver = new Thread(() ->
        {
            try
            {
                String Message;

                while((Message = Input.readLine()) != null)
                {
                    if(Message.startsWith("ONLINE:"))
                    {
                        System.out.println(
                            "\n" + Message.replace(" | ", "\n")
                        );
                        System.out.print("You: ");
                    }
                    else
                    {
                        System.out.println("\n" + Message);
                        System.out.print("You: ");
                    }
                }
            }
            catch(IOException Exception)
            {
                System.out.println("Connection closed.");
            }
        });

        Receiver.start();
    }

    // Start console chat
    public void StartChat()
    {
        try
        {
            System.out.println("Connected to Chat Server!");
            System.out.println("Type your messages below.");
            System.out.println("Type /exit to leave the chat.");

            StartReceiving();

            String Message;

            while((Message = Keyboard.readLine()) != null)
            {
                if(Message.equalsIgnoreCase("/exit"))
                {
                    break;
                }

                SendMessage(UserName + " : " + Message);
                System.out.print("You: ");
            }

            CloseConnection();
        }
        catch(IOException Exception)
        {
            System.out.println(
                "Chat Error: " + Exception.getMessage()
            );
        }
    }

    // Close connection
    public void CloseConnection() throws IOException
    {
        if(ClientSocket != null && !ClientSocket.isClosed())
        {
            ClientSocket.close();
        }
    }

    public static void main(String[] args)
    {
        try
        {
            ChatClient Client = new ChatClient("localhost", 5000);
            Client.StartChat();
        }
        catch(IOException Exception)
        {
            System.out.println(
                "Connection Error: " + Exception.getMessage()
            );
        }
    }
}
