package com.REDES.HttpFind.Controllers;

import com.REDES.HttpFind.Services.LoadService;

import java.io.OutputStream;

public class LoadController {
    private final LoadService loadService;

    public LoadController(LoadService loadService) {
        this.loadService = loadService;
    }

    public void sendResponse(OutputStream out, String realPath) throws Exception {
        String path = realPath;
        if (path == null || path.isBlank()) {
            path += "/index.html";
        }

        if (path.endsWith("/")) {
            path += "index.html";
        }

        if (!path.contains(".")) {
            path += ".html";
        }

        System.out.println("Requested path: " + realPath);

        int statusCode;
        if (realPath.endsWith("/")) {
            statusCode = loadService.verifyFile(realPath);
        } else {
            statusCode = loadService.verifyFile(path);
        }
        byte[] loadedContent = null;
        String contentType = null;

        if (statusCode == 200){
            loadedContent = loadService.loadFile(path);
            contentType = loadService.getMimeType(path);

            if (loadedContent == null) {
                statusCode = 404;
            }
        }

        if (statusCode != 200) {
            String errorFileName = null;
            switch (statusCode) {
                case 400 -> errorFileName = "400.html";
                case 404 -> errorFileName = "404.html";
                case 505 -> errorFileName = "505.html";
            }

            if (errorFileName != null){
                loadService.loadErrorFile(errorFileName, out);
            } else {
                String fallBack = "<html><body><h1>" + statusCode + " - Error</h1></body></html>";
                loadedContent = fallBack.getBytes();
            }
            contentType = "text/html";
        }

        String statusText = switch (statusCode) {
            case 200 -> "OK";
            case 404 -> "Not Found";
            case 400 -> "Bad Request";
            case 505 -> "HTTP Version Not Supported";
            default -> "Internal Server Error";
        };

        String headers = "HTTP/1.1 " + statusCode + " " + statusText + "\r\n" +
                "Content-Type: " + contentType + "\r\n" +
                "Content-Length: " + loadedContent.length + "\r\n" +
                "\r\n";

        out.write(headers.getBytes());
        out.write(loadedContent);
        out.flush();
    }
}
