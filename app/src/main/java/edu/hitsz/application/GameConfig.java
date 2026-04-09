package edu.hitsz.application;

/**
 * 游戏配置，存储屏幕尺寸等全局参数
 * Android 端在 GameSurfaceView 的 surfaceCreated/surfaceChanged 中调用 setWindowSize 设置
 */
public class GameConfig {

    public static int WINDOW_WIDTH = 512;
    public static int WINDOW_HEIGHT = 768;

    /**
     * 设置窗口/屏幕尺寸
     */
    public static void setWindowSize(int width, int height) {
        WINDOW_WIDTH = width;
        WINDOW_HEIGHT = height;
    }
}
