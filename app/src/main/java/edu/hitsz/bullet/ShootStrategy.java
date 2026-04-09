package edu.hitsz.bullet;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.bullet.BaseBullet;
import java.util.List;

/**
 * 弹道策略接口
 */
public interface ShootStrategy {
    /**
     * 执行射击策略
     * @param aircraft 发射子弹的飞机
     * @param direction 射击方向（1向下，-1向上）
     * @param power 子弹威力
     * @return 生成的子弹列表
     */
    List<BaseBullet> shoot(AbstractAircraft aircraft, int direction, int power);
}