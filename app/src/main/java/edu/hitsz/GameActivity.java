package edu.hitsz;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

import edu.hitsz.audio.AudioCenter;
import edu.hitsz.application.AbstractGameSurfaceView;
import edu.hitsz.application.EasyGameSurfaceView;
import edu.hitsz.application.HardGameSurfaceView;
import edu.hitsz.application.ImageManager;
import edu.hitsz.application.NormalGameSurfaceView;

/**
 * 游戏界面：从 Intent 读取难度，游戏结束通过 Handler 跳转到排行榜占位页
 */
public class GameActivity extends AppCompatActivity {

    private String difficulty;
    private AbstractGameSurfaceView gameView;
    private boolean musicOn = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ImageManager.init(getApplicationContext());
        setContentView(R.layout.activity_game);

        difficulty = getIntent().getStringExtra(GameConstants.EXTRA_DIFFICULTY);
        if (difficulty == null || difficulty.isEmpty()) {
            difficulty = GameConstants.DIFFICULTY_EASY;
        }

        musicOn = getIntent().getBooleanExtra(GameConstants.EXTRA_MUSIC_ON, true);
        AudioCenter.get().init(getApplicationContext());
        AudioCenter.get().setMusicEnabled(musicOn);

        FrameLayout container = findViewById(R.id.game_container);
        gameView = createGameView(difficulty);
        gameView.setMusicOn(musicOn);
        gameView.setGameOverListener(this::onGameOver);
        container.addView(gameView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void onGameOver(int score) {
        AudioCenter.get().stopBgm();
        Handler handler = new Handler(Looper.getMainLooper());
        handler.post(() -> {
            Intent intent = new Intent(GameActivity.this, RankActivity.class);
            intent.putExtra(GameConstants.EXTRA_SCORE, score);
            intent.putExtra(GameConstants.EXTRA_DIFFICULTY, difficulty);
            startActivity(intent);
            finish();
        });
    }

    private AbstractGameSurfaceView createGameView(String diff) {
        switch (diff) {
            case GameConstants.DIFFICULTY_NORMAL:
                return new NormalGameSurfaceView(this);
            case GameConstants.DIFFICULTY_HARD:
                return new HardGameSurfaceView(this);
            default:
                return new EasyGameSurfaceView(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (musicOn) {
            AudioCenter.get().resumeBgm();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        AudioCenter.get().pauseBgm();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        AudioCenter.get().pauseBgm();
    }
}
