package edu.hitsz.aircraft;

import edu.hitsz.application.ImageManager;
import edu.hitsz.application.GameConfig;
import edu.hitsz.bullet.*;

import java.util.LinkedList;
import java.util.List;

/**
 * 英雄飞机，游戏玩家操控
 * @author hitsz
 */
public class HeroAircraft extends AbstractAircraft {

    /**
     * 单例实例
     */
    private volatile static HeroAircraft instance;
    // 不同的射击策略
    private ShootStrategy straightStrategy;    // 直射策略
    private ShootStrategy scatterStrategy;     // 散射策略
    private ShootStrategy circleStrategy;      // 环射策略

    // 道具效果计时器
    private long effectEndTime = 0;
    private static final long EFFECT_DURATION = 3000; // 3秒持续时间

    /**
     * 私有构造函数
     */
    private HeroAircraft(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        this.direction = -1; // 向上射击
        this.power = 30;
        // 初始化各种策略
        this.straightStrategy = new StraightStrategy(1);    // 单发直射
        this.scatterStrategy = new FanStrategy(3, 45.0);    // 3发散弹，45度扇形
        this.circleStrategy = new CircleStrategy(8);        // 8发环形

        // 默认使用直射策略
        this.setShootStrategy(straightStrategy);
    }

    /**
     * 单例模式创建英雄机
     */
    public static HeroAircraft getInstance() {
        if (instance == null) {
            synchronized (HeroAircraft.class) {
                if (instance == null) {
                    // 使用默认参数创建英雄机
                    instance = new HeroAircraft(
                            GameConfig.WINDOW_WIDTH / 2,
                            GameConfig.WINDOW_HEIGHT - ImageManager.HERO_IMAGE.getHeight(),
                            0, 0, 1000);
                }
            }
        }
        return instance;
    }

    /**
     * 重置英雄机状态（新游戏开始时调用）
     */
    public static void reset() {
        if (instance != null) {
            instance.setHp(1000);
            instance.setLocation(GameConfig.WINDOW_WIDTH / 2,
                    GameConfig.WINDOW_HEIGHT - ImageManager.HERO_IMAGE.getHeight());
            instance.isValid = true;
        }
    }

    /**
     * 切换到散射模式（Fire道具生效），持续3秒
     */
    public void activateScatterMode() {
        this.setShootStrategy(scatterStrategy);
        this.effectEndTime = System.currentTimeMillis() + EFFECT_DURATION;
        System.out.println("FireProp active! Hero now shoots in scatter pattern for 3 seconds.");
    }

    /**
     * 切换到环射模式（BulletPlus道具生效），持续3秒
     */
    public void activateCircleMode() {
        this.setShootStrategy(circleStrategy);
        this.effectEndTime = System.currentTimeMillis() + EFFECT_DURATION;
        System.out.println("BulletPlusProp active! Hero now shoots in circle pattern for 3 seconds.");
    }

    /**
     * 检查道具效果是否结束，如果结束则恢复直射
     */
    public void checkEffect() {
        if (effectEndTime > 0 && System.currentTimeMillis() > effectEndTime) {
            this.setShootStrategy(straightStrategy);
            effectEndTime = 0;
            System.out.println("Prop effect ended. Hero back to straight shooting.");
        }
    }

    @Override
    public void forward() {
        // 英雄机由鼠标控制，不通过forward函数移动
    }

    /**
     * 重写shoot方法，在射击前检查效果状态
     */
    @Override
    public List<BaseBullet> shoot() {
        checkEffect(); // 每次射击前检查效果是否结束
        return super.shoot();
    }
}