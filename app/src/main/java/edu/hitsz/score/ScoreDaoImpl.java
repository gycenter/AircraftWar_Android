package edu.hitsz.score;

import android.content.Context;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.*;

/**
 * 得分记录DAO具体实现
 */
public class ScoreDaoImpl implements ScoreDao {
    private Map<String, List<ScoreRecord>> recordsByDifficulty;
    private final File storeFile;

    public ScoreDaoImpl(Context context) {
        recordsByDifficulty = new HashMap<>();
        Context appCtx = context.getApplicationContext();
        File dir = new File(appCtx.getFilesDir(), "score");
        storeFile = new File(dir, "scores.dat");
        loadFromFile(); // 初始化时自动加载
    }

    @Override
    public void addRecord(ScoreRecord record) {
        String difficulty = record.getDifficulty();
        recordsByDifficulty.putIfAbsent(difficulty, new ArrayList<>());
        recordsByDifficulty.get(difficulty).add(record);
        saveToFile(); // 添加后自动保存
    }

    @Override
    public List<ScoreRecord> getAllRecords(String difficulty) {
        return new ArrayList<>(recordsByDifficulty.getOrDefault(difficulty, new ArrayList<>()));
    }

    @Override
    public void clearAll(String difficulty) {
        if (difficulty == null) return;
        recordsByDifficulty.remove(difficulty);
        saveToFile();
    }

    @Override
    public void removeRecord(ScoreRecord record) {
        if (record == null) return;
        String difficulty = record.getDifficulty();
        if (difficulty == null) return;
        List<ScoreRecord> records = recordsByDifficulty.get(difficulty);
        if (records != null) {
            records.remove(record);
            saveToFile();
        }
    }

    /** 保存数据到文件 */
    private void saveToFile() {
        try {
            File parentDir = storeFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                //noinspection ResultOfMethodCallIgnored
                parentDir.mkdirs();
            }

            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(storeFile))) {
                oos.writeObject(recordsByDifficulty);
            }
        } catch (IOException e) {
            // ignore (Android 环境下不使用 System.err 输出)
        }
    }

    /** 从文件加载数据 */
    @SuppressWarnings("unchecked")
    private void loadFromFile() {
        if (!storeFile.exists()) {
            recordsByDifficulty = new HashMap<>();
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(storeFile))) {
            recordsByDifficulty = (Map<String, List<ScoreRecord>>) ois.readObject();
            if (recordsByDifficulty == null) recordsByDifficulty = new HashMap<>();
        } catch (IOException | ClassNotFoundException e) {
            recordsByDifficulty = new HashMap<>();
        }
    }
}
