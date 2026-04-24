package edu.hitsz.online;

public class RoomStateResponse {

    public static final String STATUS_WAITING = "waiting";
    public static final String STATUS_PLAYING = "playing";
    public static final String STATUS_FINISHED = "finished";

    private final String roomId;
    private final String status;
    private final String playerId;
    private final int selfScore;
    private final boolean selfDead;
    private final String rivalPlayerId;
    private final int rivalScore;
    private final boolean rivalDead;
    private final boolean finished;

    public RoomStateResponse(String roomId, String status, String playerId, int selfScore, boolean selfDead,
                             String rivalPlayerId, int rivalScore, boolean rivalDead, boolean finished) {
        this.roomId = roomId;
        this.status = status;
        this.playerId = playerId;
        this.selfScore = selfScore;
        this.selfDead = selfDead;
        this.rivalPlayerId = rivalPlayerId;
        this.rivalScore = rivalScore;
        this.rivalDead = rivalDead;
        this.finished = finished;
    }

    public String getRoomId() {
        return roomId;
    }

    public String getStatus() {
        return status;
    }

    public String getPlayerId() {
        return playerId;
    }

    public int getSelfScore() {
        return selfScore;
    }

    public boolean isSelfDead() {
        return selfDead;
    }

    public String getRivalPlayerId() {
        return rivalPlayerId;
    }

    public int getRivalScore() {
        return rivalScore;
    }

    public boolean isRivalDead() {
        return rivalDead;
    }

    public boolean isFinished() {
        return finished;
    }
}
