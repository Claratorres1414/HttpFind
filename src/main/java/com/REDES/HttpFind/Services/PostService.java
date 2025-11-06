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

        createIndexFile(rootFolder);

        return rootFolder;
    }

    public File createIndexFile(File folder){
        File indexFile = new File(folder, "index.html");

        if (!indexFile.exists()) {
            System.out.println("Criando index: " + indexFile.getAbsolutePath());
            try(FileWriter fw = new FileWriter(indexFile)) {
                fw.write(getIndexTemplate(folder));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        return indexFile;
    }

    private String getIndexTemplate(File folder) {
        String relative = rootFolder.toURI().relativize(folder.toURI()).getPath();

        return """
        <!DOCTYPE html>
        <html lang="pt-br">
        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>HttpFind</title>

            <style>
                body {
                    background-color: #1d1f21;
                    color: #f0f0f0;
                    font-family: Arial, sans-serif;
                    margin: 0;
                }
                header {
                    background-color: #2d2f31;
                    padding: 20px;
                    text-align: center;
                    border-bottom: 2px solid #3f4143;
                }
                h1 {
                    margin: 0;
                    font-size: 28px;
                    color: #61dafb;
                }
                main {
                    padding: 20px;
                }
                ul {
                    list-style: none;
                    padding-left: 0;
                }
                ul li {
                    padding: 8px;
                    background: #2a2c2e;
                    border-radius: 5px;
                    margin-bottom: 4px;
                }
                a {
                    color: #61dafb;
                    text-decoration: none;
                }
                a:hover {
                    text-decoration: underline;
                }
            </style>
        </head>
        <body>

        <header><h1>HttpFind</h1></header>
        <main>
            <p>SEJA BEM-VINDO AO MEU SERVIDOR!!!</p>
            <div id="file-list">Carregando...</div>
        </main>

        <script>
        async function updateList() {
            const res = await fetch("/files?dir=%s");
            const html = await res.text();
            document.getElementById("file-list").innerHTML = html;
        }
        updateList();
        setInterval(updateList, 3000);
        </script>

        </body>
        </html>
        """.formatted(relative);
    }

    public String getFilesList(File folder) {
        File[] files = folder.listFiles();

        StringBuilder response = new StringBuilder("<ul>");
        if (files != null) {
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
        return "<p>No such File yet</p>";
    }

    public String handleFilesRequest(String path) throws IOException {

        if (!path.startsWith("/files")) {
            return "<p>Requisição inválida para /files</p>";
        }

        String dirParam = path.replace("/files?dir=", "");

        File folder = new File(rootFolder, dirParam).getCanonicalFile();

        if (!folder.getAbsolutePath().startsWith(rootFolder.getAbsolutePath())) {
            return "<p>Acesso não permitido</p>";
        }

        return getFilesList(folder);
    }
}
