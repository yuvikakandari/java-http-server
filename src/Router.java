
import java.util.*;

public class Router {
    private final Map<String, Handler> routes = new HashMap<>();

    public void get(String path, Handler handler) {
        routes.put(path, handler);
    }
    private Handler fallback;

    public void setFallback(Handler fallback) {
        this.fallback = fallback;
    }

    public void handle(HttpRequest req, HttpResponse res) {
        Handler handler = null;
        if ("GET".equals(req.method)) {
            handler = routes.get(req.path);
        }
        if (handler == null && "GET".equals(req.method)) {
            handler = fallback;
        }
        if (handler == null) {
            res.status = 404;
            res.body = "404 Not Found: " + req.path;
            return;
        }
        handler.handle(req, res);
    }
}