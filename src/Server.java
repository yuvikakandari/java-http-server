import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws IOException {
        ServerSocket server = new ServerSocket(8080);
        System.out.println("Listening on 8080");
        while (true) {
            Socket client = server.accept();
            HttpRequest req = HttpRequest.parse(client.getInputStream());
            if (req == null) {
                client.close();
                continue;
            }
            System.out.println(req.method + " " + req.path);
            System.out.println("Headers: " + req.headers);

            String body = "You asked for " + req.method + " " + req.path;
            String response = "HTTP/1.1 200 OK\r\n"
                + "Content-Length: " + body.length() + "\r\n"
                + "\r\n" + body;
            client.getOutputStream().write(response.getBytes());
            client.close();
        }
    }
}