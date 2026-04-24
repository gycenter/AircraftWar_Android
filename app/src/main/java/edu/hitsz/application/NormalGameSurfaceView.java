package edu.hitsz.application;

import android.content.Context;
import android.util.AttributeSet;

import edu.hitsz.GameConstants;
import edu.hitsz.aircraft.AbstractEnemy;
import edu.hitsz.aircraft.BossEnemyFactory;
import edu.hitsz.aircraft.EliteEnemyFactory;
import edu.hitsz.aircraft.MobEnemyFactory;
import edu.hitsz.aircraft.SuperEliteEnemyFactory;

/**
 * 中等难度游戏视图
 * 特点：有Boss敌机，Boss血量固定，难度随时间变化
 */
public class NormalGameSurfaceView extends AbstractGameSurfaceView {

    private static final int BOSS_HP = 120;

    public NormalGameSurfaceView(Context context) {
        this(context, null);
    }

    public NormalGameSurfaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setDifficulty(GameConstants.DIFFICULTY_NORMAL);
        enemyMaxNumber = 5;
        eliteEnemyProbability = 0.2;
    }

    @Override
    protected void checkDifficultyIncrease() {
        doCheckDifficultyIncrease();
    }

    @Override
    protected void applyDifficultyAdjustments(AbstractEnemy enemy) {
        doApplyDifficultyAdjustments(enemy);
    }

    @Override
    protected int getBossHp() {
        return BOSS_HP;
    }

    @Override
    protected boolean shouldSpawnBoss() {
        return score >= bossSpawnThreshold && !bossActive && bossSpawnCount < 5;
    }

    @Override
    protected AbstractEnemy createEnemyByGameState() {
        double randomValue = Math.random();
        if (randomValue < 0.4) {
            return new MobEnemyFactory().createEnemy();
        } else if (randomValue < 0.6) {
            return new EliteEnemyFactory().createEnemy();
        } else if (randomValue < 0.8) {
            return new SuperEliteEnemyFactory().createEnemy();
        } else {
            if (shouldSpawnBoss()) {
                bossActive = true;
                bossSpawnCount++;
                bossSpawnThreshold += 1000;
                return new BossEnemyFactory().createEnemy();
            }
        }
        return null;
    }
}
