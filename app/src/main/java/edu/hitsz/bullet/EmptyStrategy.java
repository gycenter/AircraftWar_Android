package edu.hitsz.bullet;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import java.util.Collections;
import java.util.List;

/**
 * 空弹道策略 - 用于不射击的敌机
 */
public class EmptyStrategy implements ShootStrategy {
    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft, int direction, int power) {
        return Collections.emptyList(); // 返回空列表
    }
}
