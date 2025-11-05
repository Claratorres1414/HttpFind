package com.REDES.HttpFind.Services;

import com.REDES.HttpFind.Controllers.ConnectionController;

import java.io.File;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ConnectionService {
    private final PostService postService = new PostService();

    public void startServer(int port) throws IOException {
        try {
            postService.initRootFolder();
            File errorFolder = new File("resources");
            try (ServerSocket server = new ServerSocket(port)) {
                System.out.println("Server started");

                while (true) {
                    Socket client = server.accept();

                    new Thread(() -> {
                        try {
                            System.out.println("Cliente conectado: " + client.getInetAddress());
                            new ConnectionController(errorFolder).handle(client);
                        } catch (IOException e) {
                            System.out.println("Erro de Runtime no ConnectionService: " + e.getMessage());
                            throw new RuntimeException(e);
                        } finally {
                            try { client.close(); } catch (IOException ignored) {}
                        }
                    }).start();
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao conectar ao servidor: " + e.getMessage());
            throw new IOException(e);
        }
    }
}
