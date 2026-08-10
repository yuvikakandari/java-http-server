import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class HttpRequest {
    public String method;
    public String path;     // path only, no query string
    public String query;    // null when there is none
    public Map<String, String> headers = new HashMap<>();
    public Map<String, String> params = new HashMap<>();   // from ?name=yuvika
    public byte[] body = new byte[0];

    public static HttpRequest parse(InputStream in) throws IOException, BadRequestException {
        byte[] head = readHeaderBlock(in);
        if (head.length == 0) {
            return null;    // client connected but sent nothing
        }
        String[] lines = new String(head, StandardCharsets.ISO_8859_1).split("\r\n");
        String[] parts = lines[0].split(" ");
        if (parts.length != 3) {
            throw new BadRequestException("Malformed request line: " + lines[0]);
        }
        if (!parts[2].startsWith("HTTP/")) {
            throw new BadRequestException("Unsupported version: " + parts[2]);
        }

        HttpRequest req = new HttpRequest();
        req.method = parts[0].toUpperCase();
        req.path = parts[1];
        int q = req.path.indexOf('?');
        if (q >= 0) {
            req.query = req.path.substring(q + 1);
            req.path = req.path.substring(0, q);
            req.readParams();
        }

        for (int i = 1; i < lines.length; i++) {
            if (lines[i].isEmpty()) {
                break;
            }
            int colon = lines[i].indexOf(':');
            if (colon <= 0) {
                throw new BadRequestException("Malformed header: " + lines[i]);
            }
            req.headers.put(lines[i].substring(0, colon).trim().toLowerCase(),
                            lines[i].substring(colon + 1).trim());
        }

        req.readBody(in);
        return req;
    }

    // Reads bytes up to the blank line that ends the headers, so the body
    // is still waiting in the stream.
    private static byte[] readHeaderBlock(InputStream in) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        int[] last = {-1, -1, -1, -1};
        int b;
        while ((b = in.read()) != -1) {
            buf.write(b);
            last[0] = last[1]; last[1] = last[2]; last[2] = last[3]; last[3] = b;
            if (last[0] == '\r' && last[1] == '\n' && last[2] == '\r' && last[3] == '\n') {
                break;
            }
            if (buf.size() > 65536) {
                throw new IOException("Header block too large");
            }
        }
        return buf.toByteArray();
    }

    private void readBody(InputStream in) throws IOException, BadRequestException {
        String len = headers.get("content-length");
        if (len == null) {
            return;
        }
        int n;
        try {
            n = Integer.parseInt(len.trim());
        } catch (NumberFormatException e) {
            throw new BadRequestException("Bad Content-Length: " + len);
        }
        if (n < 0 || n > 1000000) {
            throw new BadRequestException("Bad Content-Length: " + len);
        }
        byte[] buf = new byte[n];
        int read = 0;
        while (read < n) {
            int r = in.read(buf, read, n - read);
            if (r == -1) {
                break;
            }
            read += r;
        }
        body = buf;
    }

    private void readParams() {
        for (String pair : query.split("&")) {
            if (pair.isEmpty()) {
                continue;
            }
            int eq = pair.indexOf('=');
            params.put(eq < 0 ? pair : pair.substring(0, eq),
                       eq < 0 ? "" : pair.substring(eq + 1));
        }
    }
}