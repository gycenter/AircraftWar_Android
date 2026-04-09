package edu.hitsz.prop;

import edu.hitsz.aircraft.HeroAircraft;

public class BloodProp extends AbstractProp {
    private int bloodAmount = 300;

    public BloodProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void activate(HeroAircraft hero) {
        int newHp = Math.min(hero.getHp() + bloodAmount, 1000); // 不超过初始血量1000
        hero.setHp(newHp);
    }
}
