package edu.hitsz.application;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import edu.hitsz.R;
import edu.hitsz.aircraft.BossEnemy;
import edu.hitsz.aircraft.EliteEnemy;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.aircraft.MobEnemy;
import edu.hitsz.aircraft.SuperEliteEnemy;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;
import edu.hitsz.prop.BloodProp;
import edu.hitsz.prop.BombProp;
import edu.hitsz.prop.BulletPlusProp;
import edu.hitsz.prop.FireProp;

import java.util.HashMap;
import java.util.Map;

/**
 * 综合管理图片的加载、访问
 * 提供图片的静态访问方法（Android 版本）
 * 使用前需调用 {@link #init(Context)} 初始化
 *
 * @author hitsz
 */
public class ImageManager {

    private static Context appContext;

    /**
     * 类名-图片 映射，存储各基类的图片
     * 可使用 CLASSNAME_IMAGE_MAP.get(obj.getClass().getName()) 获得 obj 所属基类对应的图片
     */
    private static final Map<String, Bitmap> CLASSNAME_IMAGE_MAP = new HashMap<>();

    public static Bitmap BACKGROUND_IMAGE;
    public static Bitmap BACKGROUND_IMAGE_EASY;
    public static Bitmap BACKGROUND_IMAGE_NORMAL;
    public static Bitmap BACKGROUND_IMAGE_HARD;

    public static Bitmap HERO_IMAGE;
    public static Bitmap HERO_BULLET_IMAGE;
    public static Bitmap ENEMY_BULLET_IMAGE;
    public static Bitmap MOB_ENEMY_IMAGE;
    public static Bitmap SUPER_ELITE_ENEMY_IMAGE;
    public static Bitmap BOSS_ENEMY_IMAGE;
    public static Bitmap ELITE_ENEMY_IMAGE;
    public static Bitmap BLOOD_PROP_IMAGE;
    public static Bitmap FIRE_PROP_IMAGE;
    public static Bitmap BOMB_PROP_IMAGE;
    public static Bitmap BULLETPLUS_PROP_IMAGE;

    /**
     * 初始化 ImageManager，必须在游戏启动前调用（如 MainActivity.onCreate 中）
     *
     * @param context 应用上下文，建议使用 getApplicationContext()
     */
    public static void init(Context context) {
        if (appContext != null) {
            return; // 已初始化则跳过
        }
        appContext = context.getApplicationContext();
        loadImages();
    }

    private static void loadImages() {
        if (appContext == null) {
            throw new IllegalStateException("ImageManager 未初始化，请先调用 ImageManager.init(context)");
        }

        try {
            BACKGROUND_IMAGE = loadDrawable(R.drawable.bg);
            BACKGROUND_IMAGE_EASY = loadDrawable(R.drawable.bg);
            BACKGROUND_IMAGE_NORMAL = loadDrawable(R.drawable.bg2);
            BACKGROUND_IMAGE_HARD = loadDrawable(R.drawable.bg3);

            HERO_IMAGE = loadDrawable(R.drawable.hero);
            MOB_ENEMY_IMAGE = loadDrawable(R.drawable.mob);
            HERO_BULLET_IMAGE = loadDrawable(R.drawable.bullet_hero);
            ENEMY_BULLET_IMAGE = loadDrawable(R.drawable.bullet_enemy);
            SUPER_ELITE_ENEMY_IMAGE = loadDrawable(R.drawable.eliteplus);
            BOSS_ENEMY_IMAGE = loadDrawable(R.drawable.boss);
            ELITE_ENEMY_IMAGE = loadDrawable(R.drawable.elite);
            BLOOD_PROP_IMAGE = loadDrawable(R.drawable.prop_blood);
            FIRE_PROP_IMAGE = loadDrawable(R.drawable.prop_bullet);
            BOMB_PROP_IMAGE = loadDrawable(R.drawable.prop_bomb);
            BULLETPLUS_PROP_IMAGE = loadDrawable(R.drawable.prop_bulletplus);

            CLASSNAME_IMAGE_MAP.put(HeroAircraft.class.getName(), HERO_IMAGE);
            CLASSNAME_IMAGE_MAP.put(MobEnemy.class.getName(), MOB_ENEMY_IMAGE);
            CLASSNAME_IMAGE_MAP.put(HeroBullet.class.getName(), HERO_BULLET_IMAGE);
            CLASSNAME_IMAGE_MAP.put(EnemyBullet.class.getName(), ENEMY_BULLET_IMAGE);
            CLASSNAME_IMAGE_MAP.put(EliteEnemy.class.getName(), ELITE_ENEMY_IMAGE);
            CLASSNAME_IMAGE_MAP.put(BloodProp.class.getName(), BLOOD_PROP_IMAGE);
            CLASSNAME_IMAGE_MAP.put(FireProp.class.getName(), FIRE_PROP_IMAGE);
            CLASSNAME_IMAGE_MAP.put(BombProp.class.getName(), BOMB_PROP_IMAGE);
            CLASSNAME_IMAGE_MAP.put(SuperEliteEnemy.class.getName(), SUPER_ELITE_ENEMY_IMAGE);
            CLASSNAME_IMAGE_MAP.put(BossEnemy.class.getName(), BOSS_ENEMY_IMAGE);
            CLASSNAME_IMAGE_MAP.put(BulletPlusProp.class.getName(), BULLETPLUS_PROP_IMAGE);

        } catch (Exception e) {
            throw new RuntimeException("图片加载失败，请确保 res/drawable 下存在所需资源", e);
        }
    }

    private static Bitmap loadDrawable(int resId) {
        return BitmapFactory.decodeResource(appContext.getResources(), resId);
    }

    public static Bitmap get(String className) {
        return CLASSNAME_IMAGE_MAP.get(className);
    }

    public static Bitmap get(Object obj) {
        if (obj == null) {
            return null;
        }
        return get(obj.getClass().getName());
    }

}
