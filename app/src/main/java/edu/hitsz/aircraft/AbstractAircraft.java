package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.bullet.ShootStrategy;
import edu.hitsz.bullet.StraightStrategy;

import java.util.LinkedList;
import java.util.List;

/**
 * 所有种类飞机的抽象父类：
 * 敌机（BOSS, ELITE, MOB），英雄飞机
 *
 * @author hitsz
 */
public abstract class AbstractAircraft extends AbstractFlyingObject {
    /**
     * 生命值
     */
    protected int maxHp;
    protected int hp;
    protected ShootStrategy shootStrategy; // 弹道策略
    protected int direction; // 射击方向
    protected int power; // 子弹威力

    public AbstractAircraft(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY);
        this.hp = hp;
        this.maxHp = hp;
    }

    // 设置弹道策略
    public void setShootStrategy(ShootStrategy strategy) {
        this.shootStrategy = strategy;
    }

    public void decreaseHp(int decrease){
        if(decrease > 0){
            hp -= decrease;
        }

        if(hp <= 0){
            hp=0;
            vanish();
        }
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }


    // 统一的射击方法 - 调用策略
    public List<BaseBullet> shoot() {
        if (shootStrategy != null) {
            return shootStrategy.shoot(this, direction, power);
        }
        return new LinkedList<>(); // 默认返回空列表
    }
}


