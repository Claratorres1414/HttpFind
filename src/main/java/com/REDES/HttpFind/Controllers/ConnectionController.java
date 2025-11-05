package com.REDES.HttpFind.Controllers;

import com.REDES.HttpFind.Services.LoadService;
import com.REDES.HttpFind.Services.PostService;

import java.io.*;
import java.net.Socket;

public class ConnectionController {
    private final LoadService loadService;
    private final LoadController loadController;
    private final PostService postService;
    private final PostController postController;

    public ConnectionController(File errorFolder) throws IOException {
        this.postService = new PostService();
        this.postController = new PostController();
        this.loadService = new LoadService(postService.initRootFolder(), errorFolder, postController);
        this.loadController = new LoadController(loadService);
    }

    public void handle(Socket client) throws IOException {
        try(
            BufferedReader input = new BufferedReader(
                    new InputStreamReader(client.getInputStream()));
            OutputStream output = client.getOutputStream();
        ){
            String request = input.readLine();
            if (request == null || request.isBlank()) return;

            System.out.println("Requisição: " + request);

            String path = request.split(" ")[1];

            String header;
            while ((header = input.readLine()) != null && !header.isBlank()) {
                System.out.println("Header: " + header);
            }

            System.out.println("Requisição: " + request);

            String[] parts = request.split(" ");
            if (parts.length != 3) {
                loadService.loadErrorFile("400.html", output);
                return;
            }

            String method = parts[0];
            String version = parts[2];
            System.out.println("Requisição: " + method + " / " + version);

            if (!method.equals("GET")) {
                System.out.println("Método HTTP não suportado: " + method);
                loadService.loadErrorFile("400.html", output);
                System.out.println(">> Enviando erro: 400 HTTP Bad Request");
                client.close();
                System.out.println("Cliente desconectado!!!");
                return;
            }

            if (!version.equals("HTTP/1.1")) {
                System.out.println("Versão HTTP não suportada: " + version);
                loadService.loadErrorFile("505.html", output);
                System.out.println(">> Enviando erro: 505 HTTP Version Not Supported");
                client.close();
                System.out.println("Cliente desconectado!!!");
                return;
            }

            loadController.sendResponse(output, path);
        } catch (IOException e) {
            System.out.println("Erro ao entregar resposta do servidor: " + e.getMessage());
            throw new IOException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
