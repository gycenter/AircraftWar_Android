package edu.hitsz;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;

/**
 * 开始菜单：选择难度后进入游戏
 */
public class MainActivity extends AppCompatActivity {

    private MaterialCheckBox musicCheckbox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        musicCheckbox = findViewById(R.id.music_checkbox);

        MaterialButton btnEasy = findViewById(R.id.btn_easy);
        MaterialButton btnNormal = findViewById(R.id.btn_normal);
        MaterialButton btnHard = findViewById(R.id.btn_hard);

        btnEasy.setOnClickListener(v -> startGame(GameConstants.DIFFICULTY_EASY));
        btnNormal.setOnClickListener(v -> startGame(GameConstants.DIFFICULTY_NORMAL));
        btnHard.setOnClickListener(v -> startGame(GameConstants.DIFFICULTY_HARD));
    }

    private void startGame(String difficulty) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(GameConstants.EXTRA_DIFFICULTY, difficulty);
        intent.putExtra(GameConstants.EXTRA_MUSIC_ON, musicCheckbox.isChecked());
        startActivity(intent);
    }
}
