package edu.hitsz;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;

import edu.hitsz.application.AbstractGameSurfaceView;
import edu.hitsz.application.EasyGameSurfaceView;
import edu.hitsz.application.HardGameSurfaceView;
import edu.hitsz.application.ImageManager;
import edu.hitsz.application.NormalGameSurfaceView;
import edu.hitsz.audio.AudioCenter;
import edu.hitsz.online.RoomStateResponse;
import edu.hitsz.online.VsApiClient;

public class GameActivity extends AppCompatActivity {

    private String difficulty;
    private String gameMode;
    private AbstractGameSurfaceView gameView;
    private boolean musicOn = true;

    private String serverHost;
    private int serverPort;
    private String roomId;
    private String playerId;
    private VsApiClient vsApiClient;
    private Handler onlineHandler;
    private Runnable onlinePollRunnable;
    private boolean onlineResultHandled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ImageManager.init(getApplicationContext());
        setContentView(R.layout.activity_game);

        gameMode = getIntent().getStringExtra(GameConstants.EXTRA_GAME_MODE);
        if (gameMode == null || gameMode.isEmpty()) {
            gameMode = GameConstants.GAME_MODE_SINGLE;
        }

        difficulty = getIntent().getStringExtra(GameConstants.EXTRA_DIFFICULTY);
        if (difficulty == null || difficulty.isEmpty()) {
            difficulty = GameConstants.DIFFICULTY_EASY;
        }
        if (GameConstants.GAME_MODE_ONLINE.equals(gameMode)) {
            difficulty = GameConstants.DIFFICULTY_NORMAL;
        }

        musicOn = getIntent().getBooleanExtra(GameConstants.EXTRA_MUSIC_ON, true);
        AudioCenter.get().init(getApplicationContext());
        AudioCenter.get().setMusicEnabled(musicOn);

        FrameLayout container = findViewById(R.id.game_container);
        gameView = createGameView(difficulty);
        gameView.setMusicOn(musicOn);
        gameView.setGameOverListener(this::onSingleGameOver);

        if (GameConstants.GAME_MODE_ONLINE.equals(gameMode)) {
            configureOnlineMode();
        }

        container.addView(gameView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void configureOnlineMode() {
        serverHost = getIntent().getStringExtra(GameConstants.EXTRA_SERVER_HOST);
        serverPort = getIntent().getIntExtra(GameConstants.EXTRA_SERVER_PORT, GameConstants.DEFAULT_SERVER_PORT);
        roomId = getIntent().getStringExtra(GameConstants.EXTRA_ONLINE_ROOM_ID);
        playerId = getIntent().getStringExtra(GameConstants.EXTRA_ONLINE_PLAYER_ID);
        vsApiClient = new VsApiClient(serverHost, serverPort);
        onlineHandler = new Handler(Looper.getMainLooper());

        gameView.enableOnlineMode();
        gameView.setScoreChangeListener(score -> pushOnlineUpdate(score, gameView.isLocalPlayerDead()));
        gameView.setLocalDeathListener(score -> pushOnlineUpdate(score, true));

        pushOnlineUpdate(0, false);
        startOnlinePolling();
    }

    private void pushOnlineUpdate(int score, boolean dead) {
        if (vsApiClient == null) {
            return;
        }
        vsApiClient.updateRoom(roomId, playerId, score, dead, new VsApiClient.ApiCallback<RoomStateResponse>() {
            @Override
            public void onSuccess(RoomStateResponse response) {
                runOnUiThread(() -> applyOnlineState(response));
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> gameView.updateOnlineState(
                        gameView.getRivalScore(),
                        gameView.isRivalDead(),
                        "Sync failed, retrying..."
                ));
            }
        });
    }

    private void startOnlinePolling() {
        onlinePollRunnable = new Runnable() {
            @Override
            public void run() {
                if (vsApiClient == null || onlineResultHandled) {
                    return;
                }
                vsApiClient.getRoomState(roomId, playerId, new VsApiClient.ApiCallback<RoomStateResponse>() {
                    @Override
                    public void onSuccess(RoomStateResponse response) {
                        runOnUiThread(() -> {
                            applyOnlineState(response);
                            if (!onlineResultHandled) {
                                onlineHandler.postDelayed(onlinePollRunnable, 500L);
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> {
                            gameView.updateOnlineState(
                                    gameView.getRivalScore(),
                                    gameView.isRivalDead(),
                                    "Connection failed, retrying..."
                            );
                            if (!onlineResultHandled) {
                                onlineHandler.postDelayed(onlinePollRunnable, 800L);
                            }
                        });
                    }
                });
            }
        };
        onlineHandler.post(onlinePollRunnable);
    }

    private void applyOnlineState(RoomStateResponse response) {
        String statusText = getStatusText(response);
        gameView.updateOnlineState(response.getRivalScore(), response.isRivalDead(), statusText);
        if (response.isFinished() && !onlineResultHandled) {
            onlineResultHandled = true;
            openRankPage(response.getSelfScore(), response.getRivalScore(), response.isRivalDead(), true);
        }
    }

    private String getStatusText(RoomStateResponse response) {
        if (RoomStateResponse.STATUS_WAITING.equals(response.getStatus())) {
            return getString(R.string.online_status_waiting_join);
        }
        if (response.isFinished()) {
            return getString(R.string.online_status_finished);
        }
        if (gameView.isLocalPlayerDead()) {
            return getString(R.string.online_status_waiting_finish);
        }
        if (response.isRivalDead()) {
            return getString(R.string.online_status_rival_dead);
        }
        return getString(R.string.online_status_playing);
    }

    private void onSingleGameOver(int score) {
        if (!GameConstants.GAME_MODE_ONLINE.equals(gameMode)) {
            openRankPage(score, 0, false, false);
        }
    }

    private void openRankPage(int score, int rivalScore, boolean rivalDead, boolean isOnlineResult) {
        AudioCenter.get().stopBgm();
        Handler handler = new Handler(Looper.getMainLooper());
        handler.post(() -> {
            Intent intent = new Intent(GameActivity.this, RankActivity.class);
            intent.putExtra(GameConstants.EXTRA_SCORE, score);
            intent.putExtra(GameConstants.EXTRA_DIFFICULTY, difficulty);
            intent.putExtra(GameConstants.EXTRA_RIVAL_SCORE, rivalScore);
            intent.putExtra(GameConstants.EXTRA_RIVAL_DEAD, rivalDead);
            intent.putExtra(GameConstants.EXTRA_IS_ONLINE_RESULT, isOnlineResult);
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
        if (onlineHandler != null && onlinePollRunnable != null) {
            onlineHandler.removeCallbacks(onlinePollRunnable);
        }
    }
}
