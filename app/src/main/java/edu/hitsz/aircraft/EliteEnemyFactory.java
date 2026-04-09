package edu.hitsz.aircraft;

import edu.hitsz.application.ImageManager;
import edu.hitsz.application.GameConfig;
import edu.hitsz.bullet.StraightStrategy;

public class EliteEnemyFactory extends EnemyFactory {
    @Override
    public EliteEnemy createEnemy() {
        int locationX = (int) (Math.random() * (GameConfig.WINDOW_WIDTH - ImageManager.ELITE_ENEMY_IMAGE.getWidth()));
        int locationY = (int) (Math.random() * GameConfig.WINDOW_HEIGHT * 0.05);
        int speedX = 0;
        int speedY = 8;
        int hp = 60;
        EliteEnemy enemy = new EliteEnemy(locationX, locationY, speedX, speedY, hp);
        // 配置单发直线弹道
        enemy.setShootStrategy(new StraightStrategy(1));
        return enemy;
    }
}