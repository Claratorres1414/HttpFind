package com.REDES.HttpFind.Controllers;

import com.REDES.HttpFind.Services.PostService;

import java.io.File;
import java.io.IOException;

public class PostController {
    PostService postService = new PostService();
    public File getRootFolder() throws IOException {
        return postService.initRootFolder();
    }

    public String logPage(){
        return postService.buildLogsPage();
    }
}
