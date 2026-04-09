package edu.hitsz.score;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 得分记录实体类
 */
public class ScoreRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    private String playerName;
    private int score;
    private String recordTime;
    private String difficulty;

    public ScoreRecord(String playerName, int score, String difficulty) {
        this.playerName = playerName;
        this.score = score;
        this.difficulty = difficulty;
        this.recordTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    // Getters and Setters
    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getRecordTime() { return recordTime; }
    public void setRecordTime(String recordTime) { this.recordTime = recordTime; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ScoreRecord)) return false;
        ScoreRecord that = (ScoreRecord) o;
        if (score != that.score) return false;
        if (playerName == null ? that.playerName != null : !playerName.equals(that.playerName)) return false;
        if (recordTime == null ? that.recordTime != null : !recordTime.equals(that.recordTime)) return false;
        return difficulty == null ? that.difficulty == null : difficulty.equals(that.difficulty);
    }

    @Override
    public int hashCode() {
        int result = playerName != null ? playerName.hashCode() : 0;
        result = 31 * result + score;
        result = 31 * result + (recordTime != null ? recordTime.hashCode() : 0);
        result = 31 * result + (difficulty != null ? difficulty.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        // toString方法不再包含rank
        return String.format("%-10s %-8d %s", playerName, score, recordTime);
    }
}