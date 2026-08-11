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
            if (req == null) {
                return;
            }
            System.out.println(Thread.currentThread().getName()
                + " " + req.method + " " + req.path
                + (req.query == null ? "" : "?" + req.query));

            HttpResponse res = new HttpResponse();
            router.handle(req, res);
            res.send(client.getOutputStream());
        } catch (BadRequestException e) {
            System.out.println("400 " + e.getMessage());
            try {
                HttpResponse res = new HttpResponse();
                res.status = 400;
                res.setBody("400 Bad Request: " + e.getMessage());
                res.send(client.getOutputStream());
            } catch (IOException ignored) {
            }
         } catch (java.net.SocketTimeoutException e) {
            // client connected and went quiet; just close the socket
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