package com.example.httpserver;

public class RoomState {

    public static final String STATUS_WAITING = "waiting";
    public static final String STATUS_PLAYING = "playing";
    public static final String STATUS_FINISHED = "finished";

    private final String roomId;
    private final PlayerState hostPlayer;
    private PlayerState guestPlayer;
    private String status = STATUS_WAITING;

    public RoomState(String roomId, String hostPlayerId) {
        this.roomId = roomId;
        this.hostPlayer = new PlayerState(hostPlayerId);
    }

    public synchronized JoinResult join(String playerId) {
        if (guestPlayer != null) {
            return JoinResult.error("房间已满");
        }
        guestPlayer = new PlayerState(playerId);
        status = STATUS_PLAYING;
        return JoinResult.success(playerId);
    }

    public synchronized boolean containsPlayer(String playerId) {
        return hostPlayer.getPlayerId().equals(playerId)
                || (guestPlayer != null && guestPlayer.getPlayerId().equals(playerId));
    }

    public synchronized UpdateResult update(String playerId, int score, boolean dead) {
        PlayerState player = findPlayer(playerId);
        if (player == null) {
            return UpdateResult.error("玩家不存在");
        }
        player.setScore(score);
        player.setDead(dead);
        if (hostPlayer.isDead() && guestPlayer != null && guestPlayer.isDead()) {
            status = STATUS_FINISHED;
        }
        return UpdateResult.success(snapshotFor(playerId));
    }

    public synchronized Snapshot snapshotFor(String playerId) {
        PlayerState self = findPlayer(playerId);
        if (self == null) {
            return null;
        }
        PlayerState rival = hostPlayer.getPlayerId().equals(playerId) ? guestPlayer : hostPlayer;
        return new Snapshot(
                roomId,
                status,
                self.getPlayerId(),
                self.getScore(),
                self.isDead(),
                rival == null ? null : rival.getPlayerId(),
                rival == null ? 0 : rival.getScore(),
                rival != null && rival.isDead(),
                STATUS_FINISHED.equals(status)
        );
    }

    private PlayerState findPlayer(String playerId) {
        if (hostPlayer.getPlayerId().equals(playerId)) {
            return hostPlayer;
        }
        if (guestPlayer != null && guestPlayer.getPlayerId().equals(playerId)) {
            return guestPlayer;
        }
        return null;
    }

    public static final class JoinResult {
        private final boolean success;
        private final String message;
        private final String playerId;

        private JoinResult(boolean success, String message, String playerId) {
            this.success = success;
            this.message = message;
            this.playerId = playerId;
        }

        public static JoinResult success(String playerId) {
            return new JoinResult(true, "ok", playerId);
        }

        public static JoinResult error(String message) {
            return new JoinResult(false, message, null);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public String getPlayerId() {
            return playerId;
        }
    }

    public static final class UpdateResult {
        private final boolean success;
        private final String message;
        private final Snapshot snapshot;

        private UpdateResult(boolean success, String message, Snapshot snapshot) {
            this.success = success;
            this.message = message;
            this.snapshot = snapshot;
        }

        public static UpdateResult success(Snapshot snapshot) {
            return new UpdateResult(true, "ok", snapshot);
        }

        public static UpdateResult error(String message) {
            return new UpdateResult(false, message, null);
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public Snapshot getSnapshot() {
            return snapshot;
        }
    }

    public static final class Snapshot {
        private final String roomId;
        private final String status;
        private final String playerId;
        private final int selfScore;
        private final boolean selfDead;
        private final String rivalPlayerId;
        private final int rivalScore;
        private final boolean rivalDead;
        private final boolean finished;

        public Snapshot(String roomId, String status, String playerId, int selfScore, boolean selfDead,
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
}
