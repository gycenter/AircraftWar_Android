package edu.hitsz.observer;

/**
 * 观察者接口
 * 定义观察者的通用接口，所有需要响应炸弹爆炸的对象都需要实现此接口
 * 
 * @author hitsz
 */
public interface Observer {
    
    /**
     * 当炸弹爆炸时，观察者接收通知并执行相应操作
     * 
     * @param bombPower 炸弹威力，用于计算影响程度
     */
    void onBombExplosion(int bombPower);
    
    /**
     * 获取观察者的类型，用于区分不同类型的观察者
     * 
     * @return 观察者类型
     */
    String getObserverType();
}

