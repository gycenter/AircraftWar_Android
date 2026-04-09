package edu.hitsz.aircraft;

import edu.hitsz.application.GameConfig;
import edu.hitsz.prop.*;

public class EliteEnemy extends AbstractEnemy {

    public EliteEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        this.direction = 1; // 向下射击
        this.power = 10;
    }

    @Override
    public void forward() {
        super.forward();
        // 判定 y 轴向下飞行出界
        if (locationY >= GameConfig.WINDOW_HEIGHT) {
            vanish(); // 确保调用 vanish() 方法
        }
    }

    @Override
    public AbstractProp dropProp() {
        double randomValue = Math.random();
        int x = this.getLocationX();
        int y = this.getLocationY();

        AbstractPropFactory factory;

        // 概率分布：
        // [0.0, 0.3) -> BloodProp (30%)
        // [0.3, 0.6) -> FireProp (30%)
        // [0.6, 0.9) -> BombProp (30%)
        // [0.9, 1.0] -> BulletPlusProp (10%)
        if (randomValue < 0.3) {
            factory = new BloodPropFactory();
            return factory.createProp(x, y);
        } else if (randomValue < 0.6) {
            factory = new FirePropFactory();
            return factory.createProp(x, y);
        } else if (randomValue < 0.9) {
            factory = new BombPropFactory();
            return factory.createProp(x, y);
        } else {
            factory = new BulletPlusPropFactory();
            return factory.createProp(x, y);
        }
    }
    
    @Override
    public void onBombExplosion(int bombPower) {
        // 精英敌机被炸弹清除
        vanish();
    }
    
    @Override
    public String getObserverType() {
        return "EliteEnemy";
    }
}