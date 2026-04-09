package edu.hitsz.aircraft;

import edu.hitsz.application.ImageManager;
import edu.hitsz.application.GameConfig;
import edu.hitsz.bullet.EmptyStrategy;

public class MobEnemyFactory extends EnemyFactory {
    @Override
    public MobEnemy createEnemy() {
        int locationX = (int) (Math.random() * (GameConfig.WINDOW_WIDTH - ImageManager.MOB_ENEMY_IMAGE.getWidth()));
        int locationY = (int) (Math.random() * GameConfig.WINDOW_HEIGHT * 0.05);
        int speedX = 0;
        int speedY = 10;
        int hp = 30;

        MobEnemy enemy = new MobEnemy(locationX, locationY, speedX, speedY, hp);
        // 配置空弹道策略（不射击）
        enemy.setShootStrategy(new EmptyStrategy());
        return enemy;
    }
}