import java.io.*;
import java.nio.charset.StandardCharsets;

public class HttpResponse {
    public int status = 200;
    public String contentType = "text/plain";
    public byte[] body = new byte[0];

    public void setBody(String text) {
        this.body = text.getBytes(StandardCharsets.UTF_8);
    }

    public static String reason(int status) {
        switch (status) {
            case 200: return "OK";
            case 201: return "Created";
            case 400: return "Bad Request";
            case 404: return "Not Found";
            case 405: return "Method Not Allowed";
            case 413: return "Payload Too Large";
            case 500: return "Internal Server Error";
            case 503: return "Service Unavailable";
            default: return "Status " + status;
        }
    }

    public void send(OutputStream out) throws IOException {
        String type = contentType;
        if (type.startsWith("text/")) {
            type = type + "; charset=UTF-8";
        }
        String head = "HTTP/1.1 " + status + " " + reason(status) + "\r\n"
            + "Content-Type: " + type + "\r\n"
            + "Content-Length: " + body.length + "\r\n"
            + "Connection: close\r\n"
            + "\r\n";
        out.write(head.getBytes(StandardCharsets.UTF_8));
        out.write(body);
        out.flush();
    }
}