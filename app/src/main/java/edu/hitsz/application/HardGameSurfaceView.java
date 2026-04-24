package edu.hitsz.application;

import android.content.Context;
import android.util.AttributeSet;

import edu.hitsz.GameConstants;
import edu.hitsz.aircraft.AbstractEnemy;
import edu.hitsz.aircraft.BossEnemy;
import edu.hitsz.aircraft.BossEnemyFactory;
import edu.hitsz.aircraft.EliteEnemyFactory;
import edu.hitsz.aircraft.MobEnemyFactory;
import edu.hitsz.aircraft.SuperEliteEnemyFactory;

/**
 * 困难难度游戏视图
 * 特点：有Boss敌机，Boss血量递增，难度随时间变化
 */
public class HardGameSurfaceView extends AbstractGameSurfaceView {

    private static final int BASE_BOSS_HP = 120;
    private int bossHpIncrease = 0;

    public HardGameSurfaceView(Context context) {
        this(context, null);
    }

    public HardGameSurfaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setDifficulty(GameConstants.DIFFICULTY_HARD);
        enemyMaxNumber = 7;
        eliteEnemyProbability = 0.3;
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
        return BASE_BOSS_HP + bossHpIncrease;
    }

    @Override
    protected boolean shouldSpawnBoss() {
        return score >= bossSpawnThreshold && !bossActive && bossSpawnCount < 5;
    }

    @Override
    protected void increaseDifficulty() {
        super.increaseDifficulty();
        bossHpIncrease += 20;
    }

    @Override
    protected AbstractEnemy createEnemyByGameState() {
        double randomValue = Math.random();
        if (randomValue < 0.3) {
            return new MobEnemyFactory().createEnemy();
        } else if (randomValue < 0.5) {
            return new EliteEnemyFactory().createEnemy();
        } else if (randomValue < 0.7) {
            return new SuperEliteEnemyFactory().createEnemy();
        } else {
            if (shouldSpawnBoss()) {
                bossActive = true;
                bossSpawnCount++;
                bossSpawnThreshold += 1000;
                BossEnemy boss = new BossEnemyFactory().createEnemy();
                boss.setHp(getBossHp());
                return boss;
            }
        }
        return null;
    }
}
