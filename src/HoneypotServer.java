import java.io.*;
import java.net.*;
import java.time.*;

public class Honeypot {
    public static void main(String[] args) {
        int port = 2222; // fake SSH port

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Honeypot listening on port " + port);

            while (true) {
                Socket client = serverSocket.accept();

                String clientIP = client.getInetAddress().getHostAddress();
                System.out.println("Connection from: " + clientIP);

                // Log connection
                log("Connection from: " + clientIP);

                BufferedReader in = new BufferedReader(
                        new InputStreamReader(client.getInputStream()));

                PrintWriter out = new PrintWriter(client.getOutputStream(), true);

                out.println("Fake SSH Service");
                out.println("Login:");

                String input;
                while ((input = in.readLine()) != null) {
                    log("[" + clientIP + "] " + input);
                    out.println("Access Denied");
                }

                client.close();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void log(String message) {
        try (FileWriter fw = new FileWriter("honeypot.log", true)) {
            fw.write(LocalDateTime.now() + " - " + message + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
