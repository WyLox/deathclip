package com.deathclip;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.CompletionStage;

public class OBSWebSocketClient {

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    public void saveReplayBuffer(int delaySeconds) {
        Thread t = new Thread(() -> {
            try {
                if (delaySeconds > 0) Thread.sleep(delaySeconds * 1000L);
            } catch (InterruptedException ignored) {}
            connect();
        });
        t.setDaemon(true);
        t.start();
    }

    private void connect() {
        DeathClipConfig cfg = DeathClipConfig.getInstance();
        String uri = "ws://" + cfg.host + ":" + cfg.port;

        HTTP_CLIENT.newWebSocketBuilder()
            .buildAsync(URI.create(uri), new Listener(cfg.password))
            .exceptionally(e -> {
                DeathClipMod.LOGGER.error("Could not connect to OBS WebSocket at {} — is OBS running with WebSocket server enabled? ({})",
                    uri, e.getMessage());
                return null;
            });
    }

    private static class Listener implements WebSocket.Listener {
        private final String password;
        private final StringBuilder buffer = new StringBuilder();

        Listener(String password) {
            this.password = password;
        }

        @Override
        public void onOpen(WebSocket ws) {
            ws.request(1);
        }

        @Override
        public CompletionStage<?> onText(WebSocket ws, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                handleMessage(ws, buffer.toString());
                buffer.setLength(0);
            }
            ws.request(1);
            return null;
        }

        private void handleMessage(WebSocket ws, String raw) {
            JsonObject msg = JsonParser.parseString(raw).getAsJsonObject();
            int op = msg.get("op").getAsInt();

            switch (op) {
                case 0 -> handleHello(ws, msg.getAsJsonObject("d"));
                case 2 -> sendSaveReplayBuffer(ws);
                case 7 -> handleResponse(ws, msg.getAsJsonObject("d"));
            }
        }

        private void handleHello(WebSocket ws, JsonObject d) {
            JsonObject identify = new JsonObject();
            identify.addProperty("rpcVersion", 1);

            if (d.has("authentication") && password != null && !password.isEmpty()) {
                JsonObject auth = d.getAsJsonObject("authentication");
                String challenge = auth.get("challenge").getAsString();
                String salt = auth.get("salt").getAsString();
                identify.addProperty("authentication", computeAuth(password, salt, challenge));
            }

            JsonObject out = new JsonObject();
            out.addProperty("op", 1);
            out.add("d", identify);
            ws.sendText(out.toString(), true);
        }

        private void sendSaveReplayBuffer(WebSocket ws) {
            JsonObject req = new JsonObject();
            req.addProperty("requestType", "SaveReplayBuffer");
            req.addProperty("requestId", UUID.randomUUID().toString());

            JsonObject out = new JsonObject();
            out.addProperty("op", 6);
            out.add("d", req);
            ws.sendText(out.toString(), true);
        }

        private void handleResponse(WebSocket ws, JsonObject d) {
            JsonObject status = d.getAsJsonObject("requestStatus");
            boolean ok = status.get("result").getAsBoolean();
            if (ok) {
                DeathClipMod.LOGGER.info("[DeathClip] Replay buffer saved successfully!");
            } else {
                int code = status.get("code").getAsInt();
                String comment = status.has("comment") ? status.get("comment").getAsString() : "";
                DeathClipMod.LOGGER.error("[DeathClip] Failed to save replay buffer: code={} {}", code, comment);
                if (code == 703) {
                    DeathClipMod.LOGGER.error("[DeathClip] Hint: enable the Replay Buffer in OBS (Output > Replay Buffer)");
                }
            }
            ws.sendClose(WebSocket.NORMAL_CLOSURE, "done");
        }

        private static String computeAuth(String password, String salt, String challenge) {
            try {
                MessageDigest sha = MessageDigest.getInstance("SHA-256");
                // secret = base64(sha256(password + salt))
                String secret = Base64.getEncoder().encodeToString(
                    sha.digest((password + salt).getBytes(StandardCharsets.UTF_8)));
                sha.reset();
                // auth = base64(sha256(secret + challenge))
                return Base64.getEncoder().encodeToString(
                    sha.digest((secret + challenge).getBytes(StandardCharsets.UTF_8)));
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException("SHA-256 not available", e);
            }
        }

        @Override
        public void onError(WebSocket ws, Throwable error) {
            DeathClipMod.LOGGER.error("[DeathClip] OBS WebSocket error: {}", error.getMessage());
        }
    }
}
