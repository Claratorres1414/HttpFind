package com.REDES.HttpFind.Controllers;

import com.REDES.HttpFind.Services.LogService;

import java.util.List;

public class LogController {
    private final LogService logService = new LogService();

    public String log(String method, String requestPath, int statusCode, int contentLength, String clientIp) {
        try {
            logService.log(method, requestPath, statusCode, contentLength, clientIp);
            return "Log OK";
        } catch (Exception e) {
            return ("ERRO ao salvar log: " + e);
        }
    }

    public List<String> getLogs() {
        return logService.getLogsAsStringList();
    }
}
