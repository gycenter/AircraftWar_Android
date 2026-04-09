package edu.hitsz.aircraft;

import edu.hitsz.application.GameConfig;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.FanStrategy;
import edu.hitsz.prop.*;

import java.util.LinkedList;
import java.util.List;

public class SuperEliteEnemy extends AbstractEnemy {
    private int moveDirection = 0; // 0:静止, -1:左移, 1:右移

    public SuperEliteEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        // 随机初始化移动方向
        this.moveDirection = Math.random() < 0.5 ? -1 : 1;
        this.direction = 1;
        this.power = 15;
    }

    @Override
    public void forward() {
        // 左右移动逻辑
        locationX += moveDirection * speedX;
        locationY += speedY;

        // 边界反弹
        if (locationX <= 0 || locationX >= GameConfig.WINDOW_WIDTH) {
            moveDirection = -moveDirection;
        }

        // 底部出界检测
        if (locationY >= GameConfig.WINDOW_HEIGHT) {
            vanish();
        }
    }


    @Override
    public AbstractProp dropProp() {
        // 与精英敌机相同的掉落逻辑：90%概率掉落道具
        if (Math.random() < 0.9) {
            int x = this.getLocationX();
            int y = this.getLocationY();

            // 三种道具各30%概率
            double randomValue = Math.random();
            if (randomValue < 0.3) {
                return new BloodProp(x, y, 0, 5);
            } else if (randomValue < 0.6) {
                return new FireProp(x, y, 0, 5);
            } else {
                return new BombProp(x, y, 0, 5);
            }
        }
        return null;
    }
    
    @Override
    public void onBombExplosion(int bombPower) {
        // 超级精英敌机血量减少，但不被清除
        decreaseHp(bombPower);
    }
    
    @Override
    public String getObserverType() {
        return "SuperEliteEnemy";
    }
}