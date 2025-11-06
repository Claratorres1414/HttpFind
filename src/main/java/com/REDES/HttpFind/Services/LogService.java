package com.REDES.HttpFind.Services;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class LogService {
    private final File logFile = new File("logs/server.log");

    public LogService() {
        if (!logFile.getParentFile().exists()) {
            logFile.getParentFile().mkdirs();
        }
    }

    public synchronized void log(String method, String path, int statusCode, int contentLength, String clientIp) {
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(logFile, true))) {

            out.writeLong(Instant.now().toEpochMilli());
            writeString(out, clientIp);
            writeString(out, method);
            writeString(out, path);
            out.writeShort(statusCode);
            out.writeInt(contentLength);

        } catch (IOException e) {
            System.err.println("Erro ao escrever log: " + e.getMessage());
        }
    }

    private void writeString(DataOutputStream out, String text) throws IOException {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        out.writeInt(data.length);
        out.write(data);
    }

    public List<String> getLogsAsStringList() {
        List<String> logs = new ArrayList<>();
        File file = new File("logs/server.log");
        if (!file.exists()) return logs;

        DateTimeFormatter formatter = DateTimeFormatter
                .ofPattern("yyyy-MM-dd HH:mm:ss")
                .withZone(ZoneId.systemDefault());

        try (DataInputStream in = new DataInputStream(new FileInputStream(file))) {
            while (true) {
                try {
                    long timestamp = in.readLong();
                    String clientIp = readString(in);
                    String method = readString(in);
                    String path = readString(in);
                    int statusCode = in.readUnsignedShort();
                    int contentLength = in.readInt();

                    logs.add(String.format(
                            "[%s] %s %-6s %-40s => %3d (%d bytes)",
                            formatter.format(Instant.ofEpochMilli(timestamp)),
                            clientIp,
                            method,
                            path,
                            statusCode,
                            contentLength
                    ));
                } catch (EOFException e) {
                    break;
                }
            }
        } catch (IOException e) {
            logs.add("Erro ao ler logs: " + e.getMessage());
        }
        System.out.println("LOGS LIDOS: " + logs.size());

        return logs;
    }

    private String readString(DataInputStream in) throws IOException {
        int length = in.readInt();
        byte[] data = new byte[length];
        in.readFully(data);
        return new String(data, StandardCharsets.UTF_8);
    }

}
