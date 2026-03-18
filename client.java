package JavaProject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class client {

    Socket socket;
    BufferedReader br; // Client se aane wala data read karne ke liye
    PrintWriter out;

    public client(){
        try {
            System.out.println("request sending to server");
                socket =new Socket("127.0.0.1",7777);
            System.out.println("connection done ");


            // 3. Client se data lene aur bhejne ke raste (Streams)
            br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream());

            // Methods ko call kara
            startReading();
            startWriting();


        }catch (Exception e) {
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
                        System.out.println("server terminated the chat.");
                        socket.close(); // Connection band karna
                        break;
                    }
                    System.out.println("Server: " + msg);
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

                while (!socket.isClosed()) {
                    String content = br1.readLine();
                    out.println(content);
                    out.flush(); // Data turant bhejne ke liye zaroor//

                    if(content.equals("exit")){
                        socket.close();
                        break;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        };

        new Thread(r2).start();
    }

    public static void main(String [] args){
        new client();

    }
}
