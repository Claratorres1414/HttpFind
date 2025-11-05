package com.REDES.HttpFind.Services;

import com.REDES.HttpFind.Controllers.PostController;

import java.io.File;
import java.io.OutputStream;
import java.nio.file.Files;

public class LoadService {
    private final File baseDir;
    private final File errorDir;
    private final PostController postController;

    public LoadService(File baseDir, File errorDir, PostController postController) {
        this.baseDir = baseDir;
        this.errorDir = errorDir;
        this.postController = postController;
    }

    public byte[] loadFile(String path) throws Exception {
        File file = new File(this.baseDir, path);

        if (!file.exists() || file.isDirectory()) return null;

        return Files.readAllBytes(file.toPath());
    }

    public void loadErrorFile(String path, OutputStream out) throws Exception {
        File file = new File(this.errorDir, path);
        out.write(Files.readAllBytes(file.toPath()));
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
        return "application/octet-stream";
    }

    public int verifyFile(String path) throws Exception {
        try {
            File file = new File(baseDir, path);
            if (file.isDirectory()) {
                this.postController.getIndexFile(file);
                return 200;
            }
            if (!file.exists()) return 404;
            return 200;
        } catch (Exception e) {
            return 500;
        }

    }
}
