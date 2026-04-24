package edu.hitsz.online;

public class OnlineSessionInfo {

    private final String host;
    private final int port;
    private final String roomId;
    private final String playerId;

    public OnlineSessionInfo(String host, int port, String roomId, String playerId) {
        this.host = host;
        this.port = port;
        this.roomId = roomId;
        this.playerId = playerId;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getPlayerId() {
        return playerId;
    }
}
