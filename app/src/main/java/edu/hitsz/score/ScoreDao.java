package edu.hitsz.score;

import java.util.List;

/**
 * 得分记录DAO接口
 */
public interface ScoreDao {
    /**
     * 添加得分记录
     */
    void addRecord(ScoreRecord record);

    /**
     * 获取指定难度的所有记录（原始顺序，未排序）
     */
    List<ScoreRecord> getAllRecords(String difficulty);

    /**
     * 删除指定难度的所有记录
     */
    void clearAll(String difficulty);

    /**
     * 删除指定记录
     */
    void removeRecord(ScoreRecord record);
}