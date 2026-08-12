import java.io.*;
import java.nio.charset.StandardCharsets;

public class TestRunner {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        parsesRequestLine();
        splitsQueryString();
        readsBody();
        rejectsMalformedRequestLine();
        rejectsMalformedHeader();
        routesToHandler();
        unknownPathIs404();
        wrongMethodIs405();
        queryStringStillMatchesRoute();

        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static HttpRequest request(String raw) throws Exception {
        return HttpRequest.parse(
            new ByteArrayInputStream(raw.getBytes(StandardCharsets.ISO_8859_1)));
    }

    private static void parsesRequestLine() throws Exception {
        HttpRequest req = request("GET /hello HTTP/1.1\r\nHost: localhost\r\n\r\n");
        eq("method", "GET", req.method);
        eq("path", "/hello", req.path);
        eq("header", "localhost", req.headers.get("host"));
    }

    private static void splitsQueryString() throws Exception {
        HttpRequest req = request("GET /hello?name=yuvika&x=1 HTTP/1.1\r\n\r\n");
        eq("path without query", "/hello", req.path);
        eq("query", "name=yuvika&x=1", req.query);
        eq("param", "yuvika", req.params.get("name"));
    }

    private static void readsBody() throws Exception {
        HttpRequest req = request("POST /echo HTTP/1.1\r\nContent-Length: 5\r\n\r\nhello");
        eq("body", "hello", new String(req.body, StandardCharsets.UTF_8));
    }
    private static void rejectsMalformedRequestLine() {
        try {
            request("GARBAGE\r\n\r\n");
            fail("malformed request line should throw");
        } catch (BadRequestException expected) {
            ok("malformed request line rejected");
        } catch (Exception e) {
            fail("wrong exception: " + e);
        }
    }

    private static void rejectsMalformedHeader() {
        try {
            request("GET / HTTP/1.1\r\nBrokenHeader\r\n\r\n");
            fail("malformed header should throw");
        } catch (BadRequestException expected) {
            ok("malformed header rejected");
        } catch (Exception e) {
            fail("wrong exception: " + e);
        }
    }

    private static Router demoRouter() {
        Router router = new Router();
        router.get("/hello", (req, res) -> res.setBody("Hello!"));
        return router;
    }

    private static void routesToHandler() throws Exception {
        HttpRequest req = request("GET /hello HTTP/1.1\r\n\r\n");
        HttpResponse res = new HttpResponse();
        demoRouter().handle(req, res);
        eq("routed status", 200, res.status);
        eq("routed body", "Hello!", new String(res.body, StandardCharsets.UTF_8));
    }

    private static void unknownPathIs404() throws Exception {
        HttpRequest req = request("GET /nope HTTP/1.1\r\n\r\n");
        HttpResponse res = new HttpResponse();
        demoRouter().handle(req, res);
        eq("unknown path status", 404, res.status);
    }

    private static void wrongMethodIs405() throws Exception {
        HttpRequest req = request("POST /hello HTTP/1.1\r\n\r\n");
        HttpResponse res = new HttpResponse();
        demoRouter().handle(req, res);
        eq("wrong method status", 405, res.status);
    }

    private static void queryStringStillMatchesRoute() throws Exception {
        HttpRequest req = request("GET /hello?name=yuvika HTTP/1.1\r\n\r\n");
        HttpResponse res = new HttpResponse();
        demoRouter().handle(req, res);
        eq("query string ignored for routing", 200, res.status);
    }

    private static void eq(String label, Object expected, Object actual) {
        if (expected.equals(actual)) {
            ok(label);
        } else {
            fail(label + ": expected " + expected + " but was " + actual);
        }
    }

    private static void ok(String label) {
        passed++;
        System.out.println("PASS " + label);
    }

    private static void fail(String label) {
        failed++;
        System.out.println("FAIL " + label);
    }
}