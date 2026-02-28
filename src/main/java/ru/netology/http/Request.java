package ru.netology.http;

import org.apache.http.client.utils.URLEncodedUtils;
import org.apache.http.NameValuePair;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Request {
    private final String method;
    private final String path;
    private final String version;
    private final Map<String, List<String>> queryParams;
    private final Map<String, String> headers;

    private Request(String method, String path, String version,
                    Map<String, List<String>> queryParams,
                    Map<String, String> headers) {
        this.method = method;
        this.path = path;
        this.version = version;
        this.queryParams = queryParams;
        this.headers = headers;
    }

    public static Request parse(BufferedReader reader) throws IOException {
        String requestLine = reader.readLine();
        if (requestLine == null || requestLine.isEmpty()) {
            throw new IllegalArgumentException("Empty request line");
        }

        String[] parts = requestLine.split(" ", 3);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Malformed request line");
        }

        String method = parts[0];
        String fullPath = parts[1];
        String version = parts[2];

        String path;
        String queryString = null;
        int queryIndex = fullPath.indexOf('?');
        if (queryIndex != -1) {
            path = fullPath.substring(0, queryIndex);
            queryString = fullPath.substring(queryIndex + 1);
        } else {
            path = fullPath;
        }

        Map<String, String> headers = new HashMap<>();
        String headerLine;
        while ((headerLine = reader.readLine()) != null && !headerLine.isEmpty()) {
            int colonIndex = headerLine.indexOf(':');
            if (colonIndex > 0) {
                String key = headerLine.substring(0, colonIndex).trim();
                String value = headerLine.substring(colonIndex + 1).trim();
                headers.put(key.toLowerCase(Locale.ROOT), value);
            }
        }

        Map<String, List<String>> queryParams = new HashMap<>();
        if (queryString != null && !queryString.isEmpty()) {
            List<NameValuePair> pairs = URLEncodedUtils.parse(
                    queryString, StandardCharsets.UTF_8);
            for (NameValuePair pair : pairs) {
                queryParams
                        .computeIfAbsent(pair.getName(), k -> new ArrayList<>())
                        .add(pair.getValue());
            }
        }

        return new Request(method, path, version, queryParams, headers);
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getVersion() {
        return version;
    }

    public Map<String, String> getHeaders() {
        return Collections.unmodifiableMap(headers);
    }

    public String getQueryParam(String name) {
        List<String> values = queryParams.get(name);
        return (values != null && !values.isEmpty()) ? values.get(0) : null;
    }

    public Map<String, List<String>> getQueryParams() {
        return Collections.unmodifiableMap(queryParams);
    }
}