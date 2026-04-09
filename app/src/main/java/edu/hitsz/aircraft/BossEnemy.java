package edu.hitsz.aircraft;

import edu.hitsz.application.GameConfig;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.CircleStrategy;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.prop.*;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class BossEnemy extends AbstractEnemy {
    private int moveDirection = 1; // 左右移动方向
    private boolean isActive = false;

    public BossEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        this.direction = 1;
        this.power = 20;
    }

    @Override
    public void forward() {
        // 只在屏幕上方1/2区域左右移动
        if (locationY < GameConfig.WINDOW_HEIGHT / 2) {
            locationX += moveDirection * speedX;

            // 边界反弹
            if (locationX <= 0 || locationX >= GameConfig.WINDOW_WIDTH) {
                moveDirection = -moveDirection;
            }
        } else {
            // 如果不在指定区域，向上移动
            locationY -= Math.abs(speedY);
        }

        // 激活检测：到达指定位置后开始左右移动
        if (!isActive && locationY <= GameConfig.WINDOW_HEIGHT / 2) {
            isActive = true;
            speedY = 0; // 停止向下移动
        }
    }



    @Override
    public AbstractProp dropProp() {
        // 随机掉落1-3个道具
        int dropCount = (int) (Math.random() * 3);
        List<AbstractProp> droppedProps = new ArrayList<>();

        for (int i = 0; i < dropCount; i++) {
            int x = this.getLocationX() + (int)(Math.random() * 50 - 25);
            int y = this.getLocationY();

            double randomValue = Math.random();
            AbstractProp prop;
            if (randomValue < 0.3) {
                prop = new BloodProp(x, y, 0, 5);
            } else if (randomValue < 0.6) {
                prop = new FireProp(x, y, 0, 5);
            } else {
                prop = new BombProp(x, y, 0, 5);
            }
            droppedProps.add(prop);
        }

        // 在实际游戏中，这里需要返回多个道具
        // 为简化接口，可以修改设计或使用其他方式处理多个道具
        return droppedProps.isEmpty() ? null : droppedProps.get(0);
    }

    public List<AbstractProp> dropMultipleProps() {
        List<AbstractProp> props = new ArrayList<>();
        int dropCount = (int) (Math.random() * 3);

        for (int i = 0; i < dropCount; i++) {
            int x = this.getLocationX() + (int)(Math.random() * 100 - 50);
            int y = this.getLocationY();

            double randomValue = Math.random();
            if (randomValue < 0.3) {
                props.add(new BloodPropFactory().createProp(0,5));
            } else if (randomValue < 0.6) {
                props.add(new FirePropFactory().createProp(0,5));
            } else if (randomValue < 0.9){
                props.add(new BombPropFactory().createProp(0,5));
            } else{
                props.add(new BulletPlusPropFactory().createProp(0,5));
            }
        }
        return props;
    }
    
    @Override
    public void onBombExplosion(int bombPower) {
        // Boss敌机不受炸弹影响
        // 不做任何操作
    }
    
    @Override
    public String getObserverType() {
        return "BossEnemy";
    }
}