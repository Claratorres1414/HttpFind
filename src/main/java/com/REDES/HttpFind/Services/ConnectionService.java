package com.REDES.HttpFind.Services;

import com.REDES.HttpFind.Controllers.LoadController;
import com.REDES.HttpFind.Controllers.LogController;
import com.REDES.HttpFind.Controllers.PostController;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class ConnectionService {

    private final PostController postController;
    private final PostService postService;
    private final LoadController loadController;
    private final LoadService loadService;
    private final File rootFolder;
    private final File errorsFolder;
    private final ValidationService validationService;
    private LogController logController;

    public ConnectionService() throws IOException {
        validationService = new ValidationService();
        errorsFolder = new File("resources");
        postController = new PostController();
        postService = new PostService();
        rootFolder = postController.getRootFolder();
        loadService = new LoadService(rootFolder, errorsFolder);
        loadController = new LoadController(loadService);
        logController = new LogController();
    }

    public void start(int port) throws IOException {
        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("Server started");

            while (true) {
                Socket client = server.accept();

                new Thread(() -> {
                    try {
                        System.out.println("Cliente conectado: " + client.getInetAddress());
                        handle(client);
                    } catch (IOException e) {
                        System.out.println("Erro de Runtime no ConnectionService: " + e.getMessage());
                        throw new RuntimeException(e);
                    } finally {
                        try { client.close(); } catch (IOException ignored) {}
                    }
                }).start();
            }
        }
    }

    public void handle(Socket client) throws IOException, RuntimeException {
        try (
                BufferedReader input = new BufferedReader(
                        new InputStreamReader(client.getInputStream()));
                OutputStream output = client.getOutputStream()
                ){
            String request = input.readLine();
            if (request == null || request.isBlank()){
                sendError(output, 400, client.getInetAddress().getHostAddress());
                return;
            }

            String header;
            while ((header = input.readLine()) != null && !header.isBlank()) {
                System.out.println("Header: " + header);
            }

            String[] parts = request.split(" ");
            if (parts.length != 3) {
                sendError(output, 400, client.getInetAddress().getHostAddress());
                return;
            }

            String method = parts[0];
            String version = parts[2];
            System.out.println("Requisição: " + method + " / " + version);

            if (!method.equals("GET")) {
                System.out.println("Método HTTP não suportado: " + method);
                sendError(output, 400, client.getInetAddress().getHostAddress());
                System.out.println(">> Enviando erro: 400 HTTP Bad Request");
                client.close();
                System.out.println("Cliente desconectado!!!");
                return;
            }

            if (!version.equals("HTTP/1.1")) {
                System.out.println("Versão HTTP não suportada: " + version);
                sendError(output, 505, client.getInetAddress().getHostAddress());
                System.out.println(">> Enviando erro: 505 HTTP Version Not Supported");
                client.close();
                System.out.println("Cliente desconectado!!!");
                return;
            }

            String codedPath = request.split(" ")[1];
            String path = URLDecoder.decode(codedPath, StandardCharsets.UTF_8);

            if (path.startsWith("/files")) {
                String responseBody = postService.handleFilesRequest(path);

                String headers = "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: text/html\r\n" +
                        "Content-Length: " + responseBody.getBytes().length + "\r\n" +
                        "\r\n";

                output.write(headers.getBytes());
                output.write(responseBody.getBytes());
                output.flush();

                logController.log(method, path, 200, responseBody.getBytes().length, client.getInetAddress().getHostAddress());
                return;
            }

            if (path.equals("/logs")) {
                String logsHtml = postController.logPage();

                String headers = "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: text/html\r\n" +
                        "Content-Length: " + logsHtml.getBytes().length + "\r\n" +
                        "\r\n";

                output.write(headers.getBytes());
                output.write(logsHtml.getBytes());
                output.flush();
                return;
            }

            if(path.endsWith("/")) {
                File dir = new File(rootFolder + path);
                File index = new File(dir, "index.html");

                if (index.exists()) {
                    path += "index.html";
                } else  {
                    String responseBody = postService.createIndexPage(dir);

                    String headers = "HTTP/1.1 200 OK\r\n" +
                            "Content-Type: text/html\r\n" +
                            "Content-Length: " + responseBody.getBytes().length + "\r\n" +
                            "\r\n";

                    output.write(headers.getBytes());
                    output.write(responseBody.getBytes());
                    output.flush();

                    return;
                }
            }

            int statusCode = 200;
            byte[] loaded;
            try{
                if (path.endsWith("/index.html")) {
                    postService.initRootFolder();
                    File dir = new File(rootFolder +  path).getParentFile();
                    postService.createIndexPage(dir);
                }
                loaded = loadController.load(path, statusCode);
            } catch (Exception e){
                sendError(output, 404, client.getInetAddress().getHostAddress());
                return;
            }

            String statusMessage = validationService.statusText(statusCode);
            String mimeType = validationService.getMimeType(path);

            String headers =
                    "HTTP/1.1 " + statusCode + " " + statusMessage + "\r\n" +
                            "Content-Type: " + mimeType + "\r\n" +
                            "Content-Length: " + loaded.length + "\r\n" +
                            "Connection: close\r\n" +
                            "\r\n";

            output.write(headers.getBytes());
            output.write(loaded);
            output.flush();
            logController.log(method, path, statusCode, loaded.length, client.getInetAddress().getHostAddress());
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public void sendError(OutputStream output, int statusCode, String clientIp) throws Exception {
        byte[] body = loadController.load( statusCode + ".html", statusCode);
        String statusMessage = validationService.statusText(statusCode);

        String headers =
                "HTTP/1.1 " + statusCode + " " + statusMessage + "\r\n" +
                        "Content-Type: text/html\r\n" +
                        "Content-Length: " + body.length + "\r\n" +
                        "Connection: close\r\n\r\n";

        System.out.println(headers);

        output.write(headers.getBytes());
        output.write(body);
        output.flush();
        logController.log("GET", "/" + statusCode + ".html", statusCode, body.length, clientIp);
    }
}
