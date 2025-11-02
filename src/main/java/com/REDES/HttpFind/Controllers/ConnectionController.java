package com.REDES.HttpFind.Controllers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ConnectionController {
    public void handle(Socket client) throws IOException {
        try {
            BufferedReader input = new BufferedReader(
                    new InputStreamReader(client.getInputStream()));

            PrintWriter output = new PrintWriter(
                    client.getOutputStream(), true);

            String request = input.readLine();
            System.out.println("Requisição: " + request);

            output.println("HTTP/1.1 200 OK");
            output.println("Content-Type: text/plain; charset=UTF-8");
            output.println();
            output.println("Hello World");
            client.close();
        } catch (IOException e) {
            System.out.println("Erro ao entregar resposta do servidor: " + e.getMessage());
            throw new IOException(e);
        }
    }
}
