package edu.hitsz;

/**
 * Intent 传参常量
 */
public final class GameConstants {

    private GameConstants() {}

    public static final String EXTRA_DIFFICULTY = "edu.hitsz.extra.DIFFICULTY";
    public static final String EXTRA_SCORE = "edu.hitsz.extra.SCORE";
    public static final String EXTRA_MUSIC_ON = "edu.hitsz.extra.MUSIC_ON";
    public static final String EXTRA_GAME_MODE = "edu.hitsz.extra.GAME_MODE";
    public static final String EXTRA_ONLINE_ROOM_ID = "edu.hitsz.extra.ONLINE_ROOM_ID";
    public static final String EXTRA_ONLINE_PLAYER_ID = "edu.hitsz.extra.ONLINE_PLAYER_ID";
    public static final String EXTRA_SERVER_HOST = "edu.hitsz.extra.SERVER_HOST";
    public static final String EXTRA_SERVER_PORT = "edu.hitsz.extra.SERVER_PORT";
    public static final String EXTRA_RIVAL_SCORE = "edu.hitsz.extra.RIVAL_SCORE";
    public static final String EXTRA_RIVAL_DEAD = "edu.hitsz.extra.RIVAL_DEAD";
    public static final String EXTRA_IS_ONLINE_RESULT = "edu.hitsz.extra.IS_ONLINE_RESULT";

    public static final String DIFFICULTY_EASY = "简单";
    public static final String DIFFICULTY_NORMAL = "中等";
    public static final String DIFFICULTY_HARD = "困难";

    public static final String GAME_MODE_SINGLE = "single";
    public static final String GAME_MODE_ONLINE = "online";
    public static final int DEFAULT_SERVER_PORT = 8081;
}
