package com.example.httpserver;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public class RoomHttpHandler implements HttpHandler {

    private final RoomService roomService;

    public RoomHttpHandler(RoomService roomService) {
        this.roomService = roomService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        try {
            switch (path) {
                case "/room/create":
                    handleCreate(exchange);
                    break;
                case "/room/join":
                    handleJoin(exchange);
                    break;
                case "/room/update":
                    handleUpdate(exchange);
                    break;
                case "/room/state":
                    handleState(exchange);
                    break;
                default:
                    writeJson(exchange, 404, "{\"success\":false,\"message\":\"未找到接口\"}");
                    break;
            }
        } catch (IllegalArgumentException ex) {
            writeJson(exchange, 400, "{\"success\":false,\"message\":" + JsonUtil.quote(ex.getMessage()) + "}");
        } catch (Exception ex) {
            writeJson(exchange, 500, "{\"success\":false,\"message\":\"服务器内部错误\"}");
        }
    }

    private void handleCreate(HttpExchange exchange) throws IOException {
        ensureMethod(exchange, "POST");
        ApiResponse<RoomService.CreateRoomResult> response = roomService.createRoom();
        String json = "{\"success\":true,\"message\":\"ok\",\"data\":{\"roomId\":"
                + JsonUtil.quote(response.getData().getRoomId())
                + ",\"playerId\":" + JsonUtil.quote(response.getData().getPlayerId()) + "}}";
        writeJson(exchange, 200, json);
    }

    private void handleJoin(HttpExchange exchange) throws IOException {
        ensureMethod(exchange, "POST");
        String body = JsonUtil.readBody(exchange.getRequestBody());
        String roomId = required(JsonUtil.getString(body, "roomId"), "缺少 roomId");
        ApiResponse<RoomService.JoinRoomResult> response = roomService.joinRoom(roomId);
        if (!response.isSuccess()) {
            writeJson(exchange, 409, errorJson(response.getMessage()));
            return;
        }
        String json = "{\"success\":true,\"message\":\"ok\",\"data\":{\"roomId\":"
                + JsonUtil.quote(response.getData().getRoomId())
                + ",\"playerId\":" + JsonUtil.quote(response.getData().getPlayerId()) + "}}";
        writeJson(exchange, 200, json);
    }

    private void handleUpdate(HttpExchange exchange) throws IOException {
        ensureMethod(exchange, "POST");
        String body = JsonUtil.readBody(exchange.getRequestBody());
        String roomId = required(JsonUtil.getString(body, "roomId"), "缺少 roomId");
        String playerId = required(JsonUtil.getString(body, "playerId"), "缺少 playerId");
        Integer score = JsonUtil.getInt(body, "score");
        Boolean dead = JsonUtil.getBoolean(body, "dead");
        if (score == null || dead == null) {
            throw new IllegalArgumentException("缺少 score 或 dead");
        }
        ApiResponse<RoomState.Snapshot> response = roomService.updateRoom(roomId, playerId, score, dead);
        if (!response.isSuccess()) {
            writeJson(exchange, 404, errorJson(response.getMessage()));
            return;
        }
        writeJson(exchange, 200, snapshotJson(response.getData()));
    }

    private void handleState(HttpExchange exchange) throws IOException {
        ensureMethod(exchange, "GET");
        Map<String, String> params = JsonUtil.parseQuery(exchange.getRequestURI().getRawQuery());
        String roomId = required(params.get("roomId"), "缺少 roomId");
        String playerId = required(params.get("playerId"), "缺少 playerId");
        ApiResponse<RoomState.Snapshot> response = roomService.getRoomState(roomId, playerId);
        if (!response.isSuccess()) {
            writeJson(exchange, 404, errorJson(response.getMessage()));
            return;
        }
        writeJson(exchange, 200, snapshotJson(response.getData()));
    }

    private void ensureMethod(HttpExchange exchange, String method) {
        if (!method.equalsIgnoreCase(exchange.getRequestMethod())) {
            throw new IllegalArgumentException("请求方法不支持");
        }
    }

    private String required(String value, String message) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private String snapshotJson(RoomState.Snapshot snapshot) {
        return "{\"success\":true,\"message\":\"ok\",\"data\":{\"roomId\":"
                + JsonUtil.quote(snapshot.getRoomId())
                + ",\"status\":" + JsonUtil.quote(snapshot.getStatus())
                + ",\"playerId\":" + JsonUtil.quote(snapshot.getPlayerId())
                + ",\"selfScore\":" + snapshot.getSelfScore()
                + ",\"selfDead\":" + snapshot.isSelfDead()
                + ",\"rivalPlayerId\":" + JsonUtil.quote(snapshot.getRivalPlayerId())
                + ",\"rivalScore\":" + snapshot.getRivalScore()
                + ",\"rivalDead\":" + snapshot.isRivalDead()
                + ",\"finished\":" + snapshot.isFinished()
                + "}}";
    }

    private String errorJson(String message) {
        return "{\"success\":false,\"message\":" + JsonUtil.quote(message) + "}";
    }

    private void writeJson(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
