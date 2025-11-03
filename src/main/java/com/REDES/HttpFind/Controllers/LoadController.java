package com.REDES.HttpFind.Controllers;

import com.REDES.HttpFind.Services.LoadService;

import java.io.OutputStream;

public class LoadController {
    private final LoadService loadService;

    public LoadController(LoadService loadService) {
        this.loadService = loadService;
    }

    public void sendResponse(OutputStream out, String path) throws Exception {
        if (path == null || path.equals("/")){
            path = "index";
        }
        String dot = "";
        String[] dotArray = path.split("\\.");
        if (dotArray.length == 1){
            dot = ".html";
        }
        System.out.println(path + dot);
        int statusCode = loadService.verifyFile(path + dot);
        byte[] loadedContent;

        String statusText = switch(statusCode) {
            case 200 -> "OK";
            case 404 -> "Not Found";
            case 400 -> "Bad Request";
            case 505 -> "HTTP Version Not Supported";
            default -> "Internal Server Error";
        };

        System.out.println(statusCode);

        String contentType = loadService.getMimeType(path + dot);

        if (statusCode != 200) {
            path = "resources/" + statusCode + ".html";
        }

        if (statusCode == 200) {
            loadedContent = loadService.loadFile(path + dot);
        }else if(statusCode == 400){
            loadedContent = loadService.loadErrorFile("400.html");
        }
        else if (statusCode == 404) {
            loadedContent = loadService.loadErrorFile("404.html");
        }else if(statusCode == 505){
            loadedContent = loadService.loadErrorFile("505.html");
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
