package com.example.httpserver;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RoomService {

    private final Map<String, RoomState> rooms = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public ApiResponse<CreateRoomResult> createRoom() {
        String roomId = nextRoomId();
        String playerId = nextPlayerId();
        RoomState roomState = new RoomState(roomId, playerId);
        rooms.put(roomId, roomState);
        return ApiResponse.success(new CreateRoomResult(roomId, playerId));
    }

    public ApiResponse<JoinRoomResult> joinRoom(String roomId) {
        RoomState roomState = rooms.get(roomId);
        if (roomState == null) {
            return ApiResponse.error("房间不存在");
        }
        RoomState.JoinResult result = roomState.join(nextPlayerId());
        if (!result.isSuccess()) {
            return ApiResponse.error(result.getMessage());
        }
        return ApiResponse.success(new JoinRoomResult(roomId, result.getPlayerId()));
    }

    public ApiResponse<RoomState.Snapshot> updateRoom(String roomId, String playerId, int score, boolean dead) {
        RoomState roomState = rooms.get(roomId);
        if (roomState == null) {
            return ApiResponse.error("房间不存在");
        }
        RoomState.UpdateResult result = roomState.update(playerId, score, dead);
        if (!result.isSuccess()) {
            return ApiResponse.error(result.getMessage());
        }
        return ApiResponse.success(result.getSnapshot());
    }

    public ApiResponse<RoomState.Snapshot> getRoomState(String roomId, String playerId) {
        RoomState roomState = rooms.get(roomId);
        if (roomState == null) {
            return ApiResponse.error("房间不存在");
        }
        if (!roomState.containsPlayer(playerId)) {
            return ApiResponse.error("玩家不存在");
        }
        return ApiResponse.success(roomState.snapshotFor(playerId));
    }

    private String nextRoomId() {
        String roomId;
        do {
            roomId = String.format("%06d", random.nextInt(1_000_000));
        } while (rooms.containsKey(roomId));
        return roomId;
    }

    private String nextPlayerId() {
        return "p" + Long.toHexString(Math.abs(random.nextLong()));
    }

    public static final class CreateRoomResult {
        private final String roomId;
        private final String playerId;

        public CreateRoomResult(String roomId, String playerId) {
            this.roomId = roomId;
            this.playerId = playerId;
        }

        public String getRoomId() {
            return roomId;
        }

        public String getPlayerId() {
            return playerId;
        }
    }

    public static final class JoinRoomResult {
        private final String roomId;
        private final String playerId;

        public JoinRoomResult(String roomId, String playerId) {
            this.roomId = roomId;
            this.playerId = playerId;
        }

        public String getRoomId() {
            return roomId;
        }

        public String getPlayerId() {
            return playerId;
        }
    }
}
