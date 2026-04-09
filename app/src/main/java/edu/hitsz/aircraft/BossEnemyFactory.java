package edu.hitsz.aircraft;

import edu.hitsz.application.GameConfig;
import edu.hitsz.bullet.CircleStrategy;

public class BossEnemyFactory extends EnemyFactory {
    @Override
    public BossEnemy createEnemy() {
        int locationX = GameConfig.WINDOW_WIDTH / 2;
        int locationY = 0; // 从屏幕上方进入
        int speedX = 2;       // 左右移动速度
        int speedY = 2;       // 向下移动速度
        int hp = 120;         // 极高的生命值
        BossEnemy boss = new BossEnemy(locationX, locationY, speedX, speedY, hp);
        // 配置环形弹道策略
        boss.setShootStrategy(new CircleStrategy(20));
        return boss;
    }
}