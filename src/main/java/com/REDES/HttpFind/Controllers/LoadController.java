package com.REDES.HttpFind.Controllers;

import com.REDES.HttpFind.Services.LoadService;
public class LoadController {
    LoadService loadService;

    public LoadController(LoadService loadService) {
        this.loadService = loadService;
    }

    public byte[] load(String path, int code) throws Exception {
        return this.loadService.loadFile(path, code);
    }
}
