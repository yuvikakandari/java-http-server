import java.util.*;

public class Router {
    private final Map<String, Map<String, Handler>> routes = new HashMap<>();
    private Handler fallback;

    public void add(String method, String path, Handler handler) {
        routes.computeIfAbsent(path, k -> new HashMap<>()).put(method, handler);
    }

    public void get(String path, Handler handler) {
        add("GET", path, handler);
    }

    public void post(String path, Handler handler) {
        add("POST", path, handler);
    }

    public void setFallback(Handler fallback) {
        this.fallback = fallback;
    }

    public void handle(HttpRequest req, HttpResponse res) {
        Map<String, Handler> byMethod = routes.get(req.path);
        if (byMethod != null) {
            Handler handler = byMethod.get(req.method);
            if (handler != null) {
                handler.handle(req, res);
                return;
            }
            res.status = 405;
            res.setBody("405 Method Not Allowed: " + req.method + " " + req.path);
            return;
        }
        if (fallback != null && "GET".equals(req.method)) {
            fallback.handle(req, res);
            return;
        }
        res.status = 404;
        res.setBody("404 Not Found: " + req.path);
    }
}