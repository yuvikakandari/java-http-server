// src/Server.java (replace the whole file)
import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws IOException {
        Router router = new Router();
        router.get("/", (req, res) -> res.body = "Home page");
        router.get("/hello", (req, res) -> res.body = "Hello!");
        router.get("/about", (req, res) -> res.body = "Built by Yuvika");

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

            HttpResponse res = new HttpResponse();
            router.handle(req, res);
            res.send(client.getOutputStream());
            client.close();
        }
    }
}