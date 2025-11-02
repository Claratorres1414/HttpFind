package com.REDES.HttpFind.Services;

import com.REDES.HttpFind.Controllers.ConnectionController;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ConnectionService {
    public void startServer(int port) throws IOException {
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Server started");

            while (true) {
                Socket client = server.accept();

                new Thread(() -> {
                    try {
                        new ConnectionController().handle(client);
                        System.out.println("Cliente conectado!!!");
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }).start();
            }
        } catch (IOException e) {
            System.out.println("Erro ao conectar ao servidor: " + e.getMessage());
            throw new IOException(e);
        }
    }
}
