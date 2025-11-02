package com.REDES.HttpFind.Controllers;

import java.io.OutputStream;

public class LoadController {
    public void sendResponse(OutputStream out, byte[] content, String contentType, int statusCode) throws Exception {
        String statusText = switch(statusCode) {
            case 200 -> "OK";
            case 404 -> "Not Found";
            case 400 -> "Bad Request";
            case 505 -> "HTTP Version Not Supported";
            default -> "Internal Server Error";
        };

        String headers = "HTTP/1.1 " + statusCode + " " + statusText + "\r\n" +
                "Content-Type: " + contentType + "\r\n" +
                "Content-Length: " + content.length + "\r\n" +
                "\r\n";

        out.write(headers.getBytes());
        out.write(content);
    }
}
