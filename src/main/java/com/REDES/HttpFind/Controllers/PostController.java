package com.REDES.HttpFind.Controllers;

import com.REDES.HttpFind.Services.PostService;

import java.io.File;

public class PostController {
    PostService postService = new PostService();

    public File getIndexFile(File folder) {
        File indexFile = postService.createIndexFile(folder);
        return indexFile;
    }
}
