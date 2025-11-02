package com.REDES.HttpFind;

import com.REDES.HttpFind.Services.ConnectionService;

import java.io.IOException;

public class HttpFindApplication {
    public static void main(String[] args) throws IOException {
        ConnectionService conService = new ConnectionService();
        conService.startServer(8080);
    }
}
