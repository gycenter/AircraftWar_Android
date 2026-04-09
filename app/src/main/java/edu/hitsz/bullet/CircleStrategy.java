package edu.hitsz.bullet;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;

import java.util.LinkedList;
import java.util.List;

/**
 * 环形弹道策略
 */
public class CircleStrategy implements ShootStrategy {
    private int bulletCount;

    public CircleStrategy(int bulletCount) {
        this.bulletCount = bulletCount;
    }

    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft, int direction, int power) {
        List<BaseBullet> bullets = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + direction * 2;

        for (int i = 0; i < bulletCount; i++) {
            double angle = 2 * Math.PI * i / bulletCount;
            int speedX = (int) (8 * Math.cos(angle));
            int speedY = (int) (8 * Math.sin(angle)) * direction;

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
