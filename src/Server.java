import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class Server {
    public static void main(String[] args) throws IOException {
        Router router = new Router();
        router.get("/hello", (req, res) -> {
            String name = req.params.get("name");
            res.setBody(name == null ? "Hello!" : "Hello, " + name + "!");
        });
        router.get("/about", (req, res) -> res.setBody("Built by Yuvika"));
        router.get("/slow", (req, res) -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            res.setBody("Finished slow work");
        });
        router.post("/echo", (req, res) -> {
            res.status = 201;
            res.contentType = "application/json";
            res.setBody("{\"bytes\":" + req.body.length + "}");
        });
        router.setFallback(new StaticFileHandler("public"));

        BlockingQueue<Runnable> queue = new ArrayBlockingQueue<>(100);
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
            10, 10, 60, TimeUnit.SECONDS, queue, new ThreadPoolExecutor.AbortPolicy());

        ServerSocket server = new ServerSocket(8080, 100, InetAddress.getLoopbackAddress());
        System.out.println("Listening on 8080");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down");
            try {
                server.close();
            } catch (IOException ignored) {
            }
            pool.shutdown();
        }));

        while (true) {
            Socket client = server.accept();
            try {
                client.setSoTimeout(5000);
                pool.submit(new ClientHandler(client, router));
            } catch (RejectedExecutionException e) {
                System.out.println("Queue full, rejecting");
                sendBusy(client);
            }
        }
    }

    private static void sendBusy(Socket client) {
        try {
            HttpResponse res = new HttpResponse();
            res.status = 503;
            res.setBody("503 Service Unavailable: server is at capacity");
            res.send(client.getOutputStream());
        } catch (IOException ignored) {
        } finally {
            try {
                client.close();
            } catch (IOException ignored) {
            }
        }
    }
}