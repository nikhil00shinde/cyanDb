package com.nikhil.cyandb.server;

import java.nio.charset.StandardCharsets;

import com.nikhil.cyandb.kvstore.ShardedKVStore;

public class CommandProcessor {
    private final ShardedKVStore store;

    public CommandProcessor(ShardedKVStore store){
        this.store = store;
    }

    public String process(String commandLine){
        if (commandLine == null || commandLine.isBlank()){
            return "ERR empty command";
        }

        String[] parts = commandLine.trim().split("\\s+",3);
        String command = parts[0].toUpperCase();

        try {
            return switch (command) {
                case "SET" -> handleSet(parts);
                case "GET" -> handleGet(parts);
                case "DEL" -> handleDelete(parts);
                case "EXPIRE" -> handleExpire(parts);
                case "PING" -> "PONG";
                case "STATS" -> handleStats();
                default -> "ERR unknown command";
            };
        } catch(Exception e){
            return "ERR " + e.getMessage();
        }
    }

    private String handleSet(String[] parts){
        if (parts.length < 3) {
            return "ERR usage: SET key value";
        }

        String key = parts[1];
        byte[] value = parts[2].getBytes(StandardCharsets.UTF_8);

        store.set(key, value);
        return "OK";
    }

    private String handleGet(String[] parts){
        if (parts.length < 2){
            return "ERR usage: GET key";
        }

        byte[] value = store.get(parts[1]);

        if (value == null){
            return null;
        }

        return new String(value, StandardCharsets.UTF_8);
    }

    private String handleDelete(String[] parts){
        if (parts.length < 2){
            return "ERR usage: DEL key";
        }

        store.delete(parts[1]);
        return "OK";
    }

    private String handleExpire(String[] parts){
        if (parts.length < 3){
            return "ERR usage: EXPIRE key ttlMIllis";
        }

        String key = parts[1];
        long ttlMillis = Long.parseLong(parts[2]);

        store.expire(key, ttlMillis);
        return "OK";
    }

    private String handleStats() {
        return "entries=" + store.estimatedSize();
    }

    
}
