package edu.hitsz.online;

public class RoomCreateResponse {

    private final String roomId;
    private final String playerId;

    public RoomCreateResponse(String roomId, String playerId) {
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
