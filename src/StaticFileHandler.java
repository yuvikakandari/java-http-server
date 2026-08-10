import java.io.*;
import java.nio.file.*;

public class StaticFileHandler implements Handler {
    private final Path root;

    public StaticFileHandler(String dir) {
        this.root = Paths.get(dir).toAbsolutePath().normalize();
    }

    @Override
    public void handle(HttpRequest req, HttpResponse res) {
        String p = req.path;
        if (p.equals("/")) {
            p = "/index.html";
        }
        Path file = root.resolve(p.substring(1)).normalize();

        // security: never serve files outside the public folder
        if (!file.startsWith(root) || !Files.isRegularFile(file)) {
            res.status = 404;
            res.setBody("404 Not Found: " + req.path);
            return;
        }
        try {
            res.body = Files.readAllBytes(file);
            res.contentType = typeOf(file.toString());
        } catch (IOException e) {
            res.status = 500;
            res.setBody("Server error");
        }
    }

    private String typeOf(String name) {
        String n = name.toLowerCase();
        if (n.endsWith(".html")) return "text/html";
        if (n.endsWith(".css")) return "text/css";
        if (n.endsWith(".js")) return "text/javascript";
        if (n.endsWith(".json")) return "application/json";
        if (n.endsWith(".svg")) return "image/svg+xml";
        if (n.endsWith(".png")) return "image/png";
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) return "image/jpeg";
        if (n.endsWith(".gif")) return "image/gif";
        if (n.endsWith(".ico")) return "image/x-icon";
        return "application/octet-stream";
    }
}
