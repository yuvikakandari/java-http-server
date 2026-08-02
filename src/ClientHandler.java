
import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private final Socket client;
    private final Router router;

    public ClientHandler(Socket client, Router router) {
        this.client = client;
        this.router = router;
    }

    @Override
    public void run() {
        try {
            HttpRequest req = HttpRequest.parse(client.getInputStream());
            if (req != null) {
                System.out.println(Thread.currentThread().getName()
                    + " " + req.method + " " + req.path);
                HttpResponse res = new HttpResponse();
                router.handle(req, res);
                res.send(client.getOutputStream());
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        } finally {
            try {
                client.close();
            } catch (IOException ignored) {
            }
        }
    }
}