import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class Server {
    public static void main(String[] args) throws IOException {
        Router router = new Router();
        router.get("/", (req, res) -> res.body = "Home page");
        router.get("/hello", (req, res) -> res.body = "Hello!");
        router.get("/about", (req, res) -> res.body = "Built by Yuvika");
        router.get("/slow", (req, res) -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            res.body = "Finished slow work";
        });

        ExecutorService pool = Executors.newFixedThreadPool(10);
        ServerSocket server = new ServerSocket(8080);
        System.out.println("Listening on 8080");
        while (true) {
            Socket client = server.accept();
            pool.submit(new ClientHandler(client, router));
        }
    }
}