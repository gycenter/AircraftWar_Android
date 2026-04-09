package edu.hitsz.bullet;

import edu.hitsz.observer.Observer;

/**
 * @Author hitsz
 */
public class EnemyBullet extends BaseBullet implements Observer {

    public EnemyBullet(int locationX, int locationY, int speedX, int speedY, int power) {
        super(locationX, locationY, speedX, speedY, power);
    }
    
    @Override
    public void onBombExplosion(int bombPower) {
        // 敌机子弹被炸弹清除
        vanish();
    }
    
    @Override
    public String getObserverType() {
        return "EnemyBullet";
    }

}
