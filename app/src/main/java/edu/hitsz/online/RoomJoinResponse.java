package edu.hitsz.online;

public class RoomJoinResponse {

    private final String roomId;
    private final String playerId;

    public RoomJoinResponse(String roomId, String playerId) {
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
