// src/StaticFileHandler.java
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;

public class StaticFileHandler implements Handler {
    private final Path root;

    public StaticFileHandler(String dir) {
        this.root = Paths.get(dir).toAbsolutePath().normalize();
    }

    @Override
    public void handle(HttpRequest req, HttpResponse res) {
        String p = req.path.split("\\?")[0];
        if (p.equals("/")) {
            p = "/index.html";
        }
        Path file = root.resolve(p.substring(1)).normalize();

        // security: never serve files outside the public folder
        if (!file.startsWith(root) || !Files.isRegularFile(file)) {
            res.status = 404;
            res.body = "404 Not Found: " + req.path;
            return;
        }
        try {
            res.body = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
            res.contentType = typeOf(file.toString());
        } catch (IOException e) {
            res.status = 500;
            res.body = "Server error";
        }
    }

    private String typeOf(String name) {
        if (name.endsWith(".html")) return "text/html";
        if (name.endsWith(".css")) return "text/css";
        if (name.endsWith(".js")) return "text/javascript";
        return "text/plain";
    }
}