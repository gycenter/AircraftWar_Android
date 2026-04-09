package edu.hitsz.prop;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.observer.Observer;
import edu.hitsz.observer.Subject;

import java.util.ArrayList;
import java.util.List;

public class BombProp extends AbstractProp implements Subject {
    private List<Observer> observers;
    private int bombPower = 50; // 炸弹威力
    
    public BombProp(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
        this.observers = new ArrayList<>();
    }

    @Override
    public void activate(HeroAircraft hero) {
        System.out.println("BombSupply active!");
        // 炸弹激活时通知所有观察者
        notifyObservers(bombPower);
    }
    
    @Override
    public void addObserver(Observer observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }
    
    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }
    
    @Override
    public void notifyObservers(int bombPower) {
        for (Observer observer : observers) {
            observer.onBombExplosion(bombPower);
        }
    }
    
    @Override
    public void clearObservers() {
        observers.clear();
    }
    
    /**
     * 获取炸弹威力
     * 
     * @return 炸弹威力
     */
    public int getBombPower() {
        return bombPower;
    }
    
    /**
     * 设置炸弹威力
     * 
     * @param bombPower 炸弹威力
     */
    public void setBombPower(int bombPower) {
        this.bombPower = bombPower;
    }
    
    /**
     * 获取观察者数量
     * 
     * @return 观察者数量
     */
    public int getObserversCount() {
        return observers.size();
    }
}