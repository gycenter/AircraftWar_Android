package edu.hitsz.aircraft;

import edu.hitsz.application.GameConfig;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EmptyStrategy;
import edu.hitsz.prop.AbstractProp;

import java.util.LinkedList;
import java.util.List;

/**
 * 普通敌机
 * 不可射击
 *
 * @author hitsz
 */
public class MobEnemy extends AbstractEnemy {

    public MobEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        this.direction = 1; // 向下运动
    }

    @Override
    public void forward() {
        super.forward();
        // 判定 y 轴向下飞行出界
        if (locationY >= GameConfig.WINDOW_HEIGHT ) {
            vanish();
        }
    }

    @Override
    public AbstractProp dropProp() {
        return null; // 普通敌机不掉落道具
    }
    
    @Override
    public void onBombExplosion(int bombPower) {
        // 普通敌机被炸弹清除
        vanish();
    }
    
    @Override
    public String getObserverType() {
        return "MobEnemy";
    }

}
