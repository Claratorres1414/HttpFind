package com.REDES.HttpFind.Controllers;

import com.REDES.HttpFind.Services.LoadService;

import java.io.*;
import java.net.Socket;

public class ConnectionController {
    private final LoadService loadService;
    private final LoadController loadController;

    public ConnectionController(File rootFolder) {
        this.loadService = new LoadService(rootFolder);
        this.loadController = new LoadController();
    }

    public void handle(Socket client) throws IOException {
        try(
            BufferedReader input = new BufferedReader(
                    new InputStreamReader(client.getInputStream()));
            OutputStream output = client.getOutputStream();
        ){
            String request = input.readLine();
            if (request == null) return;

            System.out.println("Requisição: " + request);

            String[] parts = request.split(" ");

            if (parts.length < 3) {
                sendError(output, 400);
                return;
            }

            String method = parts[0];
            String path = parts[1];

            if (!method.equals("GET")) {
                sendError(output, 505);
                return;
            }

            if (path.equals("/")) path = "/index.html";
            if (path.startsWith("/")) path = path.substring(1);

            byte[] content = loadService.loadFile(path);

            if (content == null) {
                sendError(output, 404);
                return;
            }

            String mime = loadService.getMimeType(path);
            loadController.sendResponse(output, content, mime, 200);

        } catch (IOException e) {
            System.out.println("Erro ao entregar resposta do servidor: " + e.getMessage());
            throw new IOException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void sendError(OutputStream out, int statusCode) throws Exception {
        String html = "<h1> Erro " + statusCode + "</h1>";
        loadController.sendResponse(out, html.getBytes(), "text/html", statusCode);
    }
}
