import java.io.*;
import java.util.*;

public class HttpRequest {
    public String method;
    public String path;
    public Map<String, String> headers = new HashMap<>();

    public static HttpRequest parse(InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in));
        String line = reader.readLine();
        if (line == null || line.isEmpty()) {
            return null;
        }
        String[] parts = line.split(" ");
        HttpRequest req = new HttpRequest();
        req.method = parts[0];
        req.path = parts[1];

        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            int colon = line.indexOf(":");
            String name = line.substring(0, colon).trim();
            String value = line.substring(colon + 1).trim();
            req.headers.put(name, value);
        }
        return req;
    }
}