package edu.hitsz.bullet;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;

import java.util.LinkedList;
import java.util.List;

/**
 * 扇形散射策略
 */
public class FanStrategy implements ShootStrategy {
    private int bulletCount;
    private double spreadAngle; // 扇形角度（度）

    public FanStrategy(int bulletCount, double spreadAngle) {
        this.bulletCount = bulletCount;
        this.spreadAngle = spreadAngle;
    }

    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft, int direction, int power) {
        List<BaseBullet> bullets = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + direction * 2;

        // 计算每个子弹的角度间隔
        double angleStep = spreadAngle / (bulletCount - 1);
        double startAngle = -spreadAngle / 2;

        for (int i = 0; i < bulletCount; i++) {
            double angle = Math.toRadians(startAngle + i * angleStep);
            int speedX = (int) (5 * Math.sin(angle));
            int speedY = (int) (10 * Math.cos(angle)) * direction;

            BaseBullet bullet;
            if (direction == -1) { // 英雄机向上射击
                bullet = new HeroBullet(x, y, speedX, speedY, power);
            } else { // 敌机向下射击
                bullet = new EnemyBullet(x, y, speedX, speedY, power);
            }
            bullets.add(bullet);
        }
        return bullets;
    }
}
