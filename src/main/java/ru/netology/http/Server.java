package ru.netology.http;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.HashMap;
import java.util.Map;

public class Server {
    private static final int PORT = 9999;
    private static final int THREAD_POOL_SIZE = 64;

    private final ExecutorService threadPool = Executors.newFixedThreadPool(THREAD_POOL_SIZE);
    private final Map<String, Function<Request, Response>> handlers = new HashMap<>();

    public Server() {
        registerHandler("/", this::handleRoot);
        registerHandler("/messages", this::handleMessages);
    }

    public void registerHandler(String path, Function<Request, Response> handler) {
        handlers.put(path, handler);
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);

            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Socket socket = serverSocket.accept();
                    threadPool.execute(() -> handleClient(socket));
                } catch (IOException e) {
                    System.err.println("Accept error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            threadPool.shutdownNow();
        }
    }

    private void handleClient(Socket socket) {
        try (socket;
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             OutputStream out = socket.getOutputStream()) {

            Request request = Request.parse(in);
            Response response = route(request);
            response.writeTo(out);

        } catch (IllegalArgumentException e) {
            try {
                Response.badRequest(e.getMessage()).writeTo(socket.getOutputStream());
            } catch (IOException ex) {
                System.err.println("Error sending response: " + ex.getMessage());
            }
        } catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }

    private Response route(Request request) {
        Function<Request, Response> handler = handlers.get(request.getPath());
        if (handler != null) {
            return handler.apply(request);
        }
        return Response.notFound("No handler for path: " + request.getPath());
    }

    private Response handleRoot(Request request) {
        String body = "<h1>Server is working!</h1>" +
                "<p>Try: <a href='/messages'>/messages</a></p>" +
                "<p>Try: <a href='/messages?last=10'>/messages?last=10</a></p>";
        return Response.ok(body);
    }

    private Response handleMessages(Request request) {
        String last = request.getQueryParam("last");
        String filter = request.getQueryParam("filter");

        StringBuilder body = new StringBuilder("<h1>Messages</h1>");

        if (last != null) {
            body.append("<p>Last: ").append(last).append("</p>");
        }
        if (filter != null) {
            body.append("<p>Filter: ").append(filter).append("</p>");
        }

        body.append("<h3>All Query Params:</h3><pre>")
                .append(request.getQueryParams())
                .append("</pre>");

        return Response.ok(body.toString());
    }

    public static void main(String[] args) {
        new Server().start();
    }
}