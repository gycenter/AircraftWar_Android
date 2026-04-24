package edu.hitsz;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import edu.hitsz.online.OnlineSessionInfo;
import edu.hitsz.online.RoomCreateResponse;
import edu.hitsz.online.RoomStateResponse;
import edu.hitsz.online.VsApiClient;

public class MainActivity extends AppCompatActivity {

    private MaterialCheckBox musicCheckbox;
    private LinearLayout singleModePanel;
    private LinearLayout onlineModePanel;
    private TextInputEditText hostInput;
    private TextInputEditText portInput;
    private TextInputEditText roomIdInput;
    private Handler handler;
    private Runnable waitingPollRunnable;
    private androidx.appcompat.app.AlertDialog waitingDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        handler = new Handler(Looper.getMainLooper());
        musicCheckbox = findViewById(R.id.music_checkbox);
        singleModePanel = findViewById(R.id.single_mode_panel);
        onlineModePanel = findViewById(R.id.online_mode_panel);
        hostInput = findViewById(R.id.et_server_host);
        portInput = findViewById(R.id.et_server_port);
        roomIdInput = findViewById(R.id.et_room_id);
        portInput.setText(String.valueOf(GameConstants.DEFAULT_SERVER_PORT));

        RadioGroup modeGroup = findViewById(R.id.mode_group);
        modeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            boolean onlineMode = checkedId == R.id.radio_online;
            singleModePanel.setVisibility(onlineMode ? android.view.View.GONE : android.view.View.VISIBLE);
            onlineModePanel.setVisibility(onlineMode ? android.view.View.VISIBLE : android.view.View.GONE);
        });

        MaterialButton btnEasy = findViewById(R.id.btn_easy);
        MaterialButton btnNormal = findViewById(R.id.btn_normal);
        MaterialButton btnHard = findViewById(R.id.btn_hard);
        MaterialButton btnCreateRoom = findViewById(R.id.btn_create_room);
        MaterialButton btnJoinRoom = findViewById(R.id.btn_join_room);

        btnEasy.setOnClickListener(v -> startSingleGame(GameConstants.DIFFICULTY_EASY));
        btnNormal.setOnClickListener(v -> startSingleGame(GameConstants.DIFFICULTY_NORMAL));
        btnHard.setOnClickListener(v -> startSingleGame(GameConstants.DIFFICULTY_HARD));
        btnCreateRoom.setOnClickListener(v -> createRoom());
        btnJoinRoom.setOnClickListener(v -> joinRoom());
    }

    private void startSingleGame(String difficulty) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(GameConstants.EXTRA_GAME_MODE, GameConstants.GAME_MODE_SINGLE);
        intent.putExtra(GameConstants.EXTRA_DIFFICULTY, difficulty);
        intent.putExtra(GameConstants.EXTRA_MUSIC_ON, musicCheckbox.isChecked());
        startActivity(intent);
    }

    private void createRoom() {
        String host = readHost();
        int port = readPort();
        if (host == null || port < 0) {
            return;
        }
        VsApiClient apiClient = new VsApiClient(host, port);
        apiClient.createRoom(new VsApiClient.ApiCallback<RoomCreateResponse>() {
            @Override
            public void onSuccess(RoomCreateResponse response) {
                runOnUiThread(() -> {
                    roomIdInput.setText(response.getRoomId());
                    showWaitingDialog(host, port, response);
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> showToast(message));
            }
        });
    }

    private void joinRoom() {
        String host = readHost();
        int port = readPort();
        String roomId = readRoomId();
        if (host == null || port < 0 || roomId == null) {
            return;
        }
        VsApiClient apiClient = new VsApiClient(host, port);
        apiClient.joinRoom(roomId, new VsApiClient.ApiCallback<edu.hitsz.online.RoomJoinResponse>() {
            @Override
            public void onSuccess(edu.hitsz.online.RoomJoinResponse response) {
                runOnUiThread(() -> startOnlineGame(new OnlineSessionInfo(
                        host,
                        port,
                        response.getRoomId(),
                        response.getPlayerId()
                )));
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> showToast(message));
            }
        });
    }

    private void showWaitingDialog(String host, int port, RoomCreateResponse response) {
        stopWaitingPoll();
        waitingDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.online_waiting_title)
                .setMessage(getString(R.string.online_waiting_message, response.getRoomId()))
                .setCancelable(false)
                .setNegativeButton(R.string.online_waiting_cancel, (dialog, which) -> stopWaitingPoll())
                .show();

        VsApiClient apiClient = new VsApiClient(host, port);
        waitingPollRunnable = new Runnable() {
            @Override
            public void run() {
                apiClient.getRoomState(response.getRoomId(), response.getPlayerId(),
                        new VsApiClient.ApiCallback<RoomStateResponse>() {
                            @Override
                            public void onSuccess(RoomStateResponse state) {
                                runOnUiThread(() -> {
                                    if (RoomStateResponse.STATUS_PLAYING.equals(state.getStatus())) {
                                        stopWaitingPoll();
                                        startOnlineGame(new OnlineSessionInfo(
                                                host,
                                                port,
                                                response.getRoomId(),
                                                response.getPlayerId()
                                        ));
                                    } else {
                                        handler.postDelayed(waitingPollRunnable, 500L);
                                    }
                                });
                            }

                            @Override
                            public void onError(String message) {
                                runOnUiThread(() -> handler.postDelayed(waitingPollRunnable, 800L));
                            }
                        });
            }
        };
        handler.post(waitingPollRunnable);
    }

    private void startOnlineGame(OnlineSessionInfo sessionInfo) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(GameConstants.EXTRA_GAME_MODE, GameConstants.GAME_MODE_ONLINE);
        intent.putExtra(GameConstants.EXTRA_DIFFICULTY, GameConstants.DIFFICULTY_NORMAL);
        intent.putExtra(GameConstants.EXTRA_MUSIC_ON, musicCheckbox.isChecked());
        intent.putExtra(GameConstants.EXTRA_SERVER_HOST, sessionInfo.getHost());
        intent.putExtra(GameConstants.EXTRA_SERVER_PORT, sessionInfo.getPort());
        intent.putExtra(GameConstants.EXTRA_ONLINE_ROOM_ID, sessionInfo.getRoomId());
        intent.putExtra(GameConstants.EXTRA_ONLINE_PLAYER_ID, sessionInfo.getPlayerId());
        startActivity(intent);
    }

    private String readHost() {
        String host = textOf(hostInput);
        if (TextUtils.isEmpty(host)) {
            showToast(getString(R.string.online_error_host_required));
            return null;
        }
        return host;
    }

    private int readPort() {
        String portText = textOf(portInput);
        if (TextUtils.isEmpty(portText)) {
            showToast(getString(R.string.online_error_port_required));
            return -1;
        }
        try {
            int port = Integer.parseInt(portText);
            if (port <= 0 || port > 65535) {
                throw new NumberFormatException();
            }
            return port;
        } catch (NumberFormatException ex) {
            showToast(getString(R.string.online_error_port_required));
            return -1;
        }
    }

    private String readRoomId() {
        String roomId = textOf(roomIdInput);
        if (TextUtils.isEmpty(roomId)) {
            showToast(getString(R.string.online_error_room_required));
            return null;
        }
        return roomId;
    }

    private String textOf(TextInputEditText inputEditText) {
        return inputEditText.getText() == null ? "" : inputEditText.getText().toString().trim();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void stopWaitingPoll() {
        if (waitingPollRunnable != null) {
            handler.removeCallbacks(waitingPollRunnable);
            waitingPollRunnable = null;
        }
        if (waitingDialog != null) {
            waitingDialog.dismiss();
            waitingDialog = null;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopWaitingPoll();
    }
}
