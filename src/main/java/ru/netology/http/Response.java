package ru.netology.http;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class Response {
    private final int statusCode;
    private final String statusText;
    private final String contentType;
    private final String body;

    public Response(int statusCode, String statusText, String contentType, String body) {
        this.statusCode = statusCode;
        this.statusText = statusText;
        this.contentType = contentType;
        this.body = body;
    }

    public static Response ok(String body) {
        return new Response(200, "OK", "text/html; charset=utf-8", body);
    }

    public static Response notFound(String message) {
        return new Response(404, "Not Found", "text/html; charset=utf-8",
                "<h1>404 Not Found</h1><p>" + message + "</p>");
    }

    public static Response methodNotAllowed(String message) {
        return new Response(405, "Method Not Allowed", "text/html; charset=utf-8",
                "<h1>405 Method Not Allowed</h1><p>" + message + "</p>");
    }

    public static Response badRequest(String message) {
        return new Response(400, "Bad Request", "text/html; charset=utf-8",
                "<h1>400 Bad Request</h1><p>" + message + "</p>");
    }

    public void writeTo(OutputStream out) throws IOException {
        byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
        String headers = "HTTP/1.1 " + statusCode + " " + statusText + "\r\n" +
                "Content-Type: " + contentType + "\r\n" +
                "Content-Length: " + bodyBytes.length + "\r\n" +
                "Connection: close\r\n" +
                "\r\n";
        out.write(headers.getBytes(StandardCharsets.UTF_8));
        out.write(bodyBytes);
        out.flush();
    }
}
