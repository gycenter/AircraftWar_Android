package edu.hitsz.bullet;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;

import java.util.LinkedList;
import java.util.List;

/**
 * 直线弹道策略
 */
public class StraightStrategy implements ShootStrategy {
    private int bulletCount;

    public StraightStrategy(int bulletCount) {
        this.bulletCount = bulletCount;
    }

    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft, int direction, int power) {
        List<BaseBullet> bullets = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + direction * 2;

        for (int i = 0; i < bulletCount; i++) {
            int offsetX = (i * 2 - bulletCount + 1) * 10;
            BaseBullet bullet;
            if (direction == -1) { // 英雄机向上射击
                bullet = new HeroBullet(x + offsetX, y, 0, direction * 8, power);
            } else { // 敌机向下射击
                bullet = new EnemyBullet(x + offsetX, y, 0, direction * 9, power);
            }
            bullets.add(bullet);
        }
        return bullets;
    }
}
