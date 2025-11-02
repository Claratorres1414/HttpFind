package com.REDES.HttpFind.Services;

import java.io.File;
import java.nio.file.Files;

public class LoadService {
    private final File baseDir;

    public LoadService(File baseDir) {
        this.baseDir = baseDir;
    }

    public byte[] loadFile(String path) throws Exception {
        File file = new File(baseDir, path);

        if (!file.exists() || file.isDirectory()) return null;

        return Files.readAllBytes(file.toPath());
    }

    public String getMimeType(String path) {
        if (path.endsWith(".html")) return "text/html";
        if (path.endsWith(".htm")) return "text/html";
        if (path.endsWith(".txt")) return "text/plain";
        if (path.endsWith(".css")) return "text/css";
        if (path.endsWith(".js")) return "application/javascript";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".jpg")) return "image/jpeg";
        if (path.endsWith(".jpeg")) return "image/jpeg";
        return "application/octet-stream"; // oq é isso?
    }
}
