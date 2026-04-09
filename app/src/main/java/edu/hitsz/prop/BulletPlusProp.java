package edu.hitsz.prop;

import edu.hitsz.aircraft.HeroAircraft;

public class BulletPlusProp extends AbstractProp {
    public BulletPlusProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void activate(HeroAircraft hero) {
        // 激活英雄机的环射模式
        hero.activateCircleMode();
        System.out.println("BulletPlusSupply active! Hero now shoots in circle pattern.");
    }
}