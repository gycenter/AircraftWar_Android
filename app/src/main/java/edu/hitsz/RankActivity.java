package edu.hitsz;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.button.MaterialButton;

import java.util.Arrays;
import java.util.List;

import edu.hitsz.score.ScoreDao;
import edu.hitsz.score.ScoreDaoImpl;
import edu.hitsz.score.ScoreListAdapter;
import edu.hitsz.score.ScoreRecord;

/**
 * 排行榜页面
 */
public class RankActivity extends AppCompatActivity {

    private String difficulty = "";
    private int score = 0;

    private TextView summary;
    private TextView emptyHint;
    private ListView listView;
    private Spinner spinnerDifficulty;
    private MaterialButton btnBack;
    private MaterialButton btnClear;

    private ScoreDao scoreDao;
    private ScoreListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rank);

        score = getIntent().getIntExtra(GameConstants.EXTRA_SCORE, 0);
        difficulty = getIntent().getStringExtra(GameConstants.EXTRA_DIFFICULTY);
        if (difficulty == null) {
            difficulty = "";
        }

        summary = findViewById(R.id.rank_score_summary);
        summary.setText(getString(R.string.rank_score_format, score, difficulty));

        emptyHint = findViewById(R.id.tv_empty_hint);
        listView = findViewById(R.id.list_rank);
        spinnerDifficulty = findViewById(R.id.spinner_difficulty);
        btnBack = findViewById(R.id.btn_back_menu);
        btnClear = findViewById(R.id.btn_clear_rank);

        scoreDao = new ScoreDaoImpl(getApplicationContext());
        adapter = new ScoreListAdapter(this, this::confirmDelete);
        listView.setAdapter(adapter);

        btnClear.setOnClickListener(v -> confirmClear());

        setupDifficultySpinner();

        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        // 如果是从游戏结束跳转且有分数，则引导保存一次
        if (score > 0 && difficulty != null && !difficulty.isEmpty()) {
            showSaveDialog();
        } else {
            refreshList();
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
        if (idx < 0) idx = 0;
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
                    if (name.isEmpty()) name = "玩家";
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
