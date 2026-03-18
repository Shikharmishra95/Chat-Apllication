package JavaProject;

import java.io.*;
import java.net.*;

public class Server {

    ServerSocket server;
    Socket socket;
    BufferedReader br; // Client se aane wala data read karne ke liye
    PrintWriter out;   // Client ko data bhejne ke liye

    public Server() {
        try {
            server = new ServerSocket(7777); // 1. Port 7777 par server khola
            System.out.println("Server is ready to accept connection...");
            System.out.println("Waiting...");

            socket = server.accept(); // 2. Client ka wait kar raha hai (Blocking call)

            // 3. Client se data lene aur bhejne ke raste (Streams)
            br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream());

            // Methods ko call kara
            startReading();
            startWriting();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void startReading() {
        // Thread 2: Client se aane waale messages ko sunne ke liye
        Runnable r1 = () -> {
            System.out.println("Reader started...");
            try {
                while (true) {
                    String msg = br.readLine();
                    if (msg.equals("exit")) {
                        System.out.println("Client terminated the chat.");
                        socket.close(); // Connection band karna
                        break;
                    }
                    System.out.println("Client: " + msg);
                }
            } catch (Exception e) {
                System.out.println("Connection Closed.");
            }
        };
        new Thread(r1).start();
    }

    public void startWriting() {
        // Thread 1: Server ke keyboard se type karke client ko bhejne ke liye
        Runnable r2 = () -> {
            System.out.println("Writer started...");
            try {
                BufferedReader br1 = new BufferedReader(new InputStreamReader(System.in));
                while ( !socket.isClosed()) {
                    String content = br1.readLine();
                    out.println(content);
                    out.flush(); // Data turant bhejne ke liye zaroori

                    if(content.equals("exit")){
                        socket.close();
                        break;
                    }
                }
            } catch (Exception e) {

            }
        };
        new Thread(r2).start();
    }

    public static void main(String[] args) {
        System.out.println("Going to start server...");
        new Server(); // Constructor call hua
    }
}
