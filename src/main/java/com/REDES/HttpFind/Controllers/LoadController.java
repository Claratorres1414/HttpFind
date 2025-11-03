package com.REDES.HttpFind.Controllers;

import com.REDES.HttpFind.Services.LoadService;

import java.io.OutputStream;

public class LoadController {
    private final LoadService loadService;

    public LoadController(LoadService loadService) {
        this.loadService = loadService;
    }

    public void sendResponse(OutputStream out, int statusCode) throws Exception {
        String statusText = switch(statusCode) {
            case 200 -> "OK";
            case 404 -> "Not Found";
            case 400 -> "Bad Request";
            case 505 -> "HTTP Version Not Supported";
            default -> "Internal Server Error";
        };

        byte[] loadedContent;

        System.out.println(statusCode);

        String path = "index.html";
        if (statusCode != 200) {
            path = "resources/" + statusCode + ".html";
        }

        String contentType = loadService.getMimeType(path);
        if (statusCode == 200) {
            loadedContent = loadService.loadFile(path);
        }
        else if (statusCode == 404){
            loadedContent = loadService.loadErrorFile("404.html"); //tá achando a pasta e o arquivo
        }else{
            return;
        }

        String headers = "HTTP/1.1 " + statusCode + " " + statusText + "\r\n" +
                "Content-Type: " + contentType + "\r\n" +
                "Content-Length: " + loadedContent.length + "\r\n" +
                "\r\n";

        out.write(headers.getBytes());
        out.write(loadedContent);
    }
}
