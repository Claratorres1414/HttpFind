package com.REDES.HttpFind.Controllers;

import com.REDES.HttpFind.Services.LoadService;

import java.io.*;
import java.net.Socket;

public class ConnectionController {
    private final LoadService loadService;
    private final LoadController loadController;

    public ConnectionController(File rootFolder, File errorFolder) {
        this.loadService = new LoadService(rootFolder, errorFolder);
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
