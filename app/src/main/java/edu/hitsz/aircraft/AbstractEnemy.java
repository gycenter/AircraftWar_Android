package edu.hitsz.aircraft;

import edu.hitsz.observer.Observer;
import edu.hitsz.prop.AbstractProp;

public abstract class AbstractEnemy extends AbstractAircraft implements Observer {
    public AbstractEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
    }

    public abstract AbstractProp dropProp();
    
    /**
     * 获取观察者类型
     * 
     * @return 观察者类型
     */
    public abstract String getObserverType();
}
