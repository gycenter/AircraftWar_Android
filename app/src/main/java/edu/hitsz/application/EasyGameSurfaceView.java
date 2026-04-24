package edu.hitsz.application;

import android.content.Context;
import android.util.AttributeSet;

import edu.hitsz.GameConstants;
import edu.hitsz.aircraft.AbstractEnemy;
import edu.hitsz.aircraft.EliteEnemyFactory;
import edu.hitsz.aircraft.MobEnemyFactory;
import edu.hitsz.aircraft.SuperEliteEnemyFactory;

/**
 * 简单难度游戏视图
 * 特点：无Boss敌机，难度不随时间变化
 */
public class EasyGameSurfaceView extends AbstractGameSurfaceView {

    public EasyGameSurfaceView(Context context) {
        this(context, null);
    }

    public EasyGameSurfaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setDifficulty(GameConstants.DIFFICULTY_EASY);
        enemyMaxNumber = 3;
        eliteEnemyProbability = 0.1;
    }

    @Override
    protected void checkDifficultyIncrease() {
        // 简单模式：难度不随时间变化
    }

    @Override
    protected void applyDifficultyAdjustments(AbstractEnemy enemy) {
        // 简单模式：不应用难度调整
    }

    @Override
    protected int getBossHp() {
        return 0;
    }

    @Override
    protected boolean shouldSpawnBoss() {
        return false;
    }

    @Override
    protected AbstractEnemy createEnemyByGameState() {
        double randomValue = Math.random();
        if (randomValue < 0.6) {
            return new MobEnemyFactory().createEnemy();
        } else if (randomValue < 0.8) {
            return new EliteEnemyFactory().createEnemy();
        } else {
            return new SuperEliteEnemyFactory().createEnemy();
        }
    }
}
