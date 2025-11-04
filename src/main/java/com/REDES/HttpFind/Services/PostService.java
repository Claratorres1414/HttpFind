package com.REDES.HttpFind.Services;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class PostService {
    private final File rootFolder = new File("wwwroot");

    public File initRootFolder() throws IOException {
        if (!rootFolder.exists()) {
            System.out.println("Criando wwwroot...");
            rootFolder.mkdirs();
        }

        File indexFile = new File(rootFolder, "index.html");

        String fileListHtml = getFilesList();

        if (!indexFile.exists()) {
            System.out.println("Criando index...");
            try (FileWriter fileWriter = new FileWriter(indexFile)) {
                fileWriter.write("""
                        <!DOCTYPE html>
                        <html lang="pt-br">
                            <head>
                                <meta charset="utf-8">
                                <title>HttpFind</title>
                            </head>
                            <body>
                                <h1>HttpFind</h1>
                                <p>SEJA BEM-VINDO AO MEU SERVIDOR!!!</p>
                               \s"""
                        + fileListHtml +
                        """
                            </body>
                        </html>
                        """);
            }
        }

        return rootFolder;
    }

    public String getFilesList() {
        File[] files = rootFolder.listFiles();

        StringBuilder response = new StringBuilder("<ul>");
        for (File file : files) {
            if (file.isDirectory()) {
                response.append("<li>[DIR] <a href=\"")
                        .append(file.getName())
                        .append("/\">")
                        .append(file.getName())
                        .append("</a></li>");
            } else {
                response.append("<li><a href=\"")
                        .append(file.getName())
                        .append("\">")
                        .append(file.getName())
                        .append("</a></li>");
            }
        }
        response.append("</ul>");
        return response.toString();
    }
}
