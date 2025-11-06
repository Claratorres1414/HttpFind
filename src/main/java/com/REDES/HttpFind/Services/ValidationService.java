package com.REDES.HttpFind.Services;

public class ValidationService {
    public String statusText(int statusCode) {
        return switch (statusCode) {
            case 200 -> "OK";
            case 404 -> "Not Found";
            case 400 -> "Bad Request";
            case 505 -> "HTTP Version Not Supported";
            default -> "Internal Server Error";
        };
    }

    public String getMimeType(String path) {
        if (path.endsWith(".html")) return "text/html";
        if (path.endsWith(".htm")) return "text/html";
        if (path.endsWith(".txt")) return "text/plain";
        if (path.endsWith(".css")) return "text/css";
        if (path.endsWith(".js")) return "application/javascript";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".jpg")) return "image/jpeg";
        if (path.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream";
    }
}
