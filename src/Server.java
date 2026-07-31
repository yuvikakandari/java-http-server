import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(8080);
        System.out.println("Listening on 8080");
        while (true) {
            Socket client = server.accept();
            System.out.println("client connected");
            OutputStream out = client.getOutputStream();
            String body = "Hello";
            String response = "HTTP/1.1 200 OK\r\n"
                + "Content-Length: " + body.length() + "\r\n"
                + "\r\n" + body;
            out.write(response.getBytes());
            client.close();
        }
    }
}