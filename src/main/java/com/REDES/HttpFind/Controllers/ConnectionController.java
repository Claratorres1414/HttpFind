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
            if (request == null) return;

            System.out.println("Requisição: " + request);

            String path = request.split(" ")[1];

            loadController.sendResponse(output, path);
        } catch (IOException e) {
            System.out.println("Erro ao entregar resposta do servidor: " + e.getMessage());
            throw new IOException(e);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
