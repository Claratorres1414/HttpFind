package com.REDES.HttpFind.Services;

import java.io.File;
import java.nio.file.Files;

public class LoadService {
    private final File baseDir;
    private final File errorDir;

    public LoadService(File baseDir, File errorDir) {
        this.baseDir = baseDir;
        this.errorDir = errorDir;
    }

    public byte[] loadFile(String path, int statusCode) throws Exception {
        if (statusCode != 200) {
            File file = new File(errorDir, path);
            return Files.readAllBytes(file.toPath());
        }
        File file = new File(baseDir, path);
        return Files.readAllBytes(file.toPath());
    }
}