# java-http-server
# Java HTTP Server

A multi-threaded HTTP/1.1 server built from scratch in Java using only the standard library (no Tomcat, no Spring).

## Features
- Accepts TCP connections with `ServerSocket`
- Parses the HTTP request line and headers
- Builds responses with correct status codes (200, 404, 500)
- Route registration: `router.get("/hello", handler)`
- Handles many clients at once with a fixed thread pool (`ExecutorService`)
- Serves static HTML/CSS/JS from `public/`, with protection against path traversal

## Project structure
```
src/
  Server.java             entry point, routes, thread pool
  ClientHandler.java      handles one connection
  HttpRequest.java        request parser
  HttpResponse.java       response builder
  Router.java             maps paths to handlers
  Handler.java            handler interface
  StaticFileHandler.java  serves files from public/
public/
  index.html
```

## How to run
```
javac src/*.java
java -cp src Server
```
Open http://localhost:8080 in your browser.

## Concurrency demo
`/slow` sleeps for 3 seconds. Open it in 3 tabs: all finish together because each request runs on its own pool thread.

## What I learned
- How HTTP works at the text level
- Sockets, blocking I/O and thread pools
- Why frameworks like Spring Boot exist and what they hide

## Future work
- Serve images and other binary files
- POST requests and request bodies
- Keep-alive connections
- Rebuild the same server with Spring Boot and compare