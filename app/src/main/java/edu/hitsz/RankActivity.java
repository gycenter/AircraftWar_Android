package edu.hitsz;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Arrays;
import java.util.List;

import edu.hitsz.score.ScoreDao;
import edu.hitsz.score.ScoreDaoImpl;
import edu.hitsz.score.ScoreListAdapter;
import edu.hitsz.score.ScoreRecord;

public class RankActivity extends AppCompatActivity {

    private String difficulty = "";
    private int score = 0;
    private int rivalScore = 0;
    private boolean isOnlineResult = false;
    private boolean hasGameResult = false;

    private TextView summary;
    private TextView emptyHint;
    private ListView listView;
    private Spinner spinnerDifficulty;
    private MaterialButton btnBack;
    private MaterialButton btnClear;
    private LinearLayout onlineResultPanel;
    private TextView onlineMyScore;
    private TextView onlineRivalScore;
    private TextView onlineResultStatus;

    private ScoreDao scoreDao;
    private ScoreListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rank);

        hasGameResult = getIntent().hasExtra(GameConstants.EXTRA_SCORE);
        score = getIntent().getIntExtra(GameConstants.EXTRA_SCORE, 0);
        rivalScore = getIntent().getIntExtra(GameConstants.EXTRA_RIVAL_SCORE, 0);
        isOnlineResult = getIntent().getBooleanExtra(GameConstants.EXTRA_IS_ONLINE_RESULT, false);
        difficulty = getIntent().getStringExtra(GameConstants.EXTRA_DIFFICULTY);
        if (difficulty == null) {
            difficulty = GameConstants.DIFFICULTY_EASY;
        }

        summary = findViewById(R.id.rank_score_summary);
        summary.setText(getString(R.string.rank_score_format, score, difficulty));

        emptyHint = findViewById(R.id.tv_empty_hint);
        listView = findViewById(R.id.list_rank);
        spinnerDifficulty = findViewById(R.id.spinner_difficulty);
        btnBack = findViewById(R.id.btn_back_menu);
        btnClear = findViewById(R.id.btn_clear_rank);
        onlineResultPanel = findViewById(R.id.online_result_panel);
        onlineMyScore = findViewById(R.id.online_my_score);
        onlineRivalScore = findViewById(R.id.online_rival_score);
        onlineResultStatus = findViewById(R.id.online_result_status);

        scoreDao = new ScoreDaoImpl(getApplicationContext());
        adapter = new ScoreListAdapter(this, this::confirmDelete);
        listView.setAdapter(adapter);

        btnClear.setOnClickListener(v -> confirmClear());
        setupDifficultySpinner();
        setupOnlineResult();

        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        if (hasGameResult && difficulty != null && !difficulty.isEmpty()) {
            showSaveDialog();
        } else {
            refreshList();
        }
    }

    private void setupOnlineResult() {
        if (!isOnlineResult) {
            onlineResultPanel.setVisibility(View.GONE);
            return;
        }
        onlineResultPanel.setVisibility(View.VISIBLE);
        onlineMyScore.setText(getString(R.string.online_result_my_score, score));
        onlineRivalScore.setText(getString(R.string.online_result_rival_score, rivalScore));
        if (score > rivalScore) {
            onlineResultStatus.setText(R.string.online_result_win);
        } else if (score < rivalScore) {
            onlineResultStatus.setText(R.string.online_result_lose);
        } else {
            onlineResultStatus.setText(R.string.online_result_draw);
        }
    }

    private void setupDifficultySpinner() {
        List<String> difficulties = Arrays.asList(
                GameConstants.DIFFICULTY_EASY,
                GameConstants.DIFFICULTY_NORMAL,
                GameConstants.DIFFICULTY_HARD
        );

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, difficulties
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(spinnerAdapter);

        int idx = difficulties.indexOf(difficulty);
        if (idx < 0) {
            idx = 0;
        }
        spinnerDifficulty.setSelection(idx);

        spinnerDifficulty.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String selected = difficulties.get(position);
                if (selected != null && selected.equals(difficulty)) {
                    return;
                }
                difficulty = selected;
                refreshList();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
    }

    private void refreshList() {
        List<ScoreRecord> records = scoreDao.getAllRecords(difficulty);
        adapter.setData(records);
        boolean empty = records == null || records.isEmpty();
        emptyHint.setVisibility(empty ? View.VISIBLE : View.GONE);
        listView.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void showSaveDialog() {
        final EditText input = new EditText(this);
        input.setHint(R.string.rank_enter_name_hint);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(12)});

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.rank_enter_name_title)
                .setView(input)
                .setCancelable(false)
                .setPositiveButton(R.string.rank_save, (dialog, which) -> {
                    String name = input.getText() == null ? "" : input.getText().toString().trim();
                    if (name.isEmpty()) {
                        name = getString(R.string.default_player_name);
                    }
                    scoreDao.addRecord(new ScoreRecord(name, score, difficulty));
                    refreshList();
                })
                .setNegativeButton(R.string.rank_skip, (dialog, which) -> refreshList())
                .show();
    }

    private void confirmClear() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.rank_confirm_clear)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    scoreDao.clearAll(difficulty);
                    refreshList();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void confirmDelete(ScoreRecord record) {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.rank_confirm_delete)
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    scoreDao.removeRecord(record);
                    refreshList();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
