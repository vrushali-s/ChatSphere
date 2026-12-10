# ChatSphere – Java Desktop Chat Application

ChatSphere is a standalone, GUI-based multi-client chat application developed using Java Swing and TCP Socket Programming. It enables multiple users to communicate in real time through group messaging and private messaging using a client-server architecture.

The application currently supports multiple users connecting from separate windows on the same computer.

## Features

- **User Login:** Connect using a unique username.
- **Group Messaging:** Exchange messages with all connected users.
- **Private Messaging:** Send direct messages to specific users.
- **Online Users:** View currently connected users.
- **Multiple Clients:** Connect multiple users simultaneously.
- **Unique Username Validation:** Prevent duplicate usernames.
- **Graphical User Interface:** User-friendly interface built with Java Swing.
- **Multithreading:** Handle multiple client connections concurrently.

## Technologies Used

- Java
- Java Swing
- TCP Socket Programming
- Multithreading
- Maven
- NetBeans IDE

## Application Screenshots

### Login Screen
![Login Screen](screenshots/login_screen.png)

### Chat Window
![Chat Window](screenshots/chat_window.png)

### Online Users
![Online Users](screenshots/online_users.png)

### Multiple Users and Private Messaging
![Multiple Users and Private Messaging](screenshots/multiple_users_and_private_messaging.png)

## Application Architecture

ChatSphere follows a client-server architecture.

- **Server:** Manages client connections, username validation, message broadcasting, private messaging, and online user tracking.
- **Client:** Connects to the server and sends and receives messages.
- **GUI:** Provides the desktop interface for user interaction.

## How to Run

1. Clone or download this repository.
2. Open the project in NetBeans IDE.
3. Allow Maven to resolve the project dependencies.
4. Build the project.
5. Run the project using the configured main class.
6. Enter a unique username in the login window.
7. Use the **New User** button to open additional login windows on the same computer.

**Note:** The current implementation uses `localhost` and port `5000`, so the server and clients run on the same computer.

## Project Structure

```text
ChatSphere/
├── src/
│   └── main/
│       └── java/
│           ├── Server/
│           ├── client/
│           └── GUI/
├── screenshots/
├── pom.xml
├── README.md
└── .gitignore
```

## Future Enhancement

- Support connections between computers over a network.
- Package the application as an executable JAR for easier distribution.

## Author

**Vrushali Shinde**

- GitHub: [vrushali-s](https://github.com/vrushali-s)
- LinkedIn: [Vrushali Shinde](https://linkedin.com/in/vrushali-s-a33473237)