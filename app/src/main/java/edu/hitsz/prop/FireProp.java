package edu.hitsz.prop;

import edu.hitsz.aircraft.HeroAircraft;

public class FireProp extends AbstractProp {
    public FireProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void activate(HeroAircraft hero) {
        // 激活英雄机的散射模式
        hero.activateScatterMode();
        System.out.println("FireSupply active! Hero now shoots in scatter pattern.");
    }
}