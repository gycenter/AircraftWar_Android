package edu.hitsz.aircraft;

import edu.hitsz.application.GameConfig;
import edu.hitsz.bullet.FanStrategy;

public class SuperEliteEnemyFactory extends EnemyFactory {
    @Override
    public SuperEliteEnemy createEnemy() {
        int locationX = (int) (Math.random() * (GameConfig.WINDOW_WIDTH - 100)) + 50;
        int locationY = (int) (Math.random() * GameConfig.WINDOW_HEIGHT * 0.1);
        int speedX = 2; // 左右移动速度
        int speedY = 5; // 向下移动速度
        int hp = 90;   // 比精英敌机更高的生命值
        SuperEliteEnemy enemy = new SuperEliteEnemy(locationX, locationY, speedX, speedY, hp);
        // 配置扇形散射策略
        enemy.setShootStrategy(new FanStrategy(3, 60.0));
        return enemy;
    }
}