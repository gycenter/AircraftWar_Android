package edu.hitsz.application;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import edu.hitsz.GameConstants;
import edu.hitsz.audio.AudioCenter;
import edu.hitsz.aircraft.AbstractEnemy;
import edu.hitsz.aircraft.BossEnemy;
import edu.hitsz.aircraft.EliteEnemy;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.aircraft.MobEnemy;
import edu.hitsz.aircraft.SuperEliteEnemy;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.prop.AbstractProp;
import edu.hitsz.prop.BombProp;

public abstract class AbstractGameSurfaceView extends SurfaceView implements SurfaceHolder.Callback, Runnable {

    public interface GameOverListener {
        void onGameOver(int score);
    }

    public interface ScoreChangeListener {
        void onScoreChanged(int score);
    }

    public interface LocalDeathListener {
        void onLocalPlayerDead(int score);
    }

    protected SurfaceHolder holder;
    protected Thread gameThread;
    protected volatile boolean isRunning = false;
    protected int backGroundTop = 0;
    protected int timeInterval = 40;
    protected final HeroAircraft heroAircraft;
    protected final List<AbstractEnemy> enemyAircrafts;
    protected final List<BaseBullet> heroBullets;
    protected final List<BaseBullet> enemyBullets;
    protected final List<AbstractProp> props;

    protected int enemyMaxNumber = 5;
    protected int score = 0;
    protected int time = 0;
    protected int cycleDuration = 600;
    protected int cycleTime = 0;
    protected boolean gameOverFlag = false;

    protected boolean bossActive = false;
    protected int bossSpawnThreshold = 500;
    protected int bossSpawnCount = 0;

    protected String difficulty;
    protected int difficultyIncreaseInterval = 20000;
    protected int lastDifficultyIncreaseTime = 0;
    protected double eliteEnemyProbability = 0.2;
    protected double mobEnemyHpMultiplier = 1.0;
    protected double mobEnemySpeedMultiplier = 1.0;

    protected GameOverListener gameOverListener;
    protected Paint scorePaint;
    protected boolean musicOn = true;

    private boolean onlineMode = false;
    private boolean localPlayerDead = false;
    private boolean rivalDead = false;
    private int rivalScore = 0;
    private String onlineStatusText = "";
    private ScoreChangeListener scoreChangeListener;
    private LocalDeathListener localDeathListener;
    private int lastPublishedScore = Integer.MIN_VALUE;
    private boolean localDeathNotified = false;

    public AbstractGameSurfaceView(Context context) {
        this(context, null);
    }

    public AbstractGameSurfaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        holder = getHolder();
        holder.addCallback(this);

        heroAircraft = HeroAircraft.getInstance();
        enemyAircrafts = new LinkedList<>();
        heroBullets = new LinkedList<>();
        enemyBullets = new LinkedList<>();
        props = new LinkedList<>();

        scorePaint = new Paint();
        scorePaint.setColor(Color.RED);
        scorePaint.setTextSize(44);
        scorePaint.setTypeface(Typeface.DEFAULT_BOLD);
        scorePaint.setAntiAlias(true);
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public void setMusicOn(boolean musicOn) {
        this.musicOn = musicOn;
        AudioCenter.get().init(getContext().getApplicationContext());
        AudioCenter.get().setMusicEnabled(musicOn);
    }

    public void setGameOverListener(GameOverListener listener) {
        this.gameOverListener = listener;
    }

    public void setScoreChangeListener(ScoreChangeListener scoreChangeListener) {
        this.scoreChangeListener = scoreChangeListener;
    }

    public void setLocalDeathListener(LocalDeathListener localDeathListener) {
        this.localDeathListener = localDeathListener;
    }

    public void enableOnlineMode() {
        this.onlineMode = true;
        this.onlineStatusText = "联机对战中";
    }

    public void updateOnlineState(int rivalScore, boolean rivalDead, String statusText) {
        this.rivalScore = rivalScore;
        this.rivalDead = rivalDead;
        this.onlineStatusText = statusText == null ? "" : statusText;
    }

    public int getScoreValue() {
        return score;
    }

    public int getRivalScore() {
        return rivalScore;
    }

    public boolean isRivalDead() {
        return rivalDead;
    }

    public boolean isLocalPlayerDead() {
        return localPlayerDead;
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        int w = getWidth();
        int h = getHeight();
        if (w > 0 && h > 0) {
            GameConfig.setWindowSize(w, h);
        }
        HeroAircraft.reset();
        startGame();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        if (width > 0 && height > 0) {
            GameConfig.setWindowSize(width, height);
        }
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        stopGame();
    }

    public void startGame() {
        if (isRunning) {
            return;
        }

        int w = getWidth();
        int h = getHeight();
        if (w > 0 && h > 0) {
            GameConfig.setWindowSize(w, h);
        }
        HeroAircraft.reset();

        score = 0;
        time = 0;
        cycleTime = 0;
        gameOverFlag = false;
        bossActive = false;
        bossSpawnCount = 0;
        backGroundTop = 0;
        localPlayerDead = false;
        rivalDead = false;
        rivalScore = 0;
        localDeathNotified = false;
        lastPublishedScore = Integer.MIN_VALUE;
        enemyAircrafts.clear();
        heroBullets.clear();
        enemyBullets.clear();
        props.clear();

        if (musicOn) {
            AudioCenter.get().playBgm(AudioCenter.BgmType.GAME);
        }

        isRunning = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void stopGame() {
        isRunning = false;
        AudioCenter.get().stopBgm();
        if (gameThread != null) {
            try {
                gameThread.join(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            gameThread = null;
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (gameOverFlag || localPlayerDead) {
            return true;
        }

        int x = (int) event.getX();
        int y = (int) event.getY();
        if (x >= 0 && x <= GameConfig.WINDOW_WIDTH && y >= 0 && y <= GameConfig.WINDOW_HEIGHT) {
            heroAircraft.setLocation(x, y);
        }
        return true;
    }

    @Override
    public void run() {
        long lastTime = System.currentTimeMillis();
        while (isRunning && holder.getSurface().isValid()) {
            long now = System.currentTimeMillis();
            long elapsed = now - lastTime;
            if (elapsed >= timeInterval) {
                lastTime = now;
                gameUpdate();
                drawFrame();
            } else {
                try {
                    Thread.sleep(1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    protected void gameUpdate() {
        if (gameOverFlag) {
            publishScoreIfNeeded();
            return;
        }

        time += timeInterval;

        if (timeCountAndNewCycleJudge()) {
            checkDifficultyIncrease();
            if (enemyAircrafts.size() < enemyMaxNumber && !bossActive) {
                AbstractEnemy enemy = createEnemyByGameState();
                if (enemy != null) {
                    enemyAircrafts.add(enemy);
                    applyDifficultyAdjustments(enemy);
                    if (enemy instanceof BossEnemy) {
                        bossActive = true;
                        if (musicOn) {
                            AudioCenter.get().playBgm(AudioCenter.BgmType.BOSS);
                        }
                    }
                }
            }
            shootAction();
        }

        bulletsMoveAction();
        aircraftsMoveAction();
        propsMoveAction();
        crashCheckAction();
        postProcessAction();
        publishScoreIfNeeded();

        if (heroAircraft.getHp() <= 0) {
            handleHeroDeath();
        }
    }

    private void handleHeroDeath() {
        if (localPlayerDead) {
            return;
        }
        localPlayerDead = true;
        gameOverFlag = true;
        if (musicOn) {
            AudioCenter.get().playSfx(AudioCenter.SfxType.GAME_OVER);
        }
        AudioCenter.get().stopBgm();
        if (onlineMode) {
            if (!localDeathNotified && localDeathListener != null) {
                localDeathNotified = true;
                post(() -> localDeathListener.onLocalPlayerDead(score));
            }
        } else if (gameOverListener != null) {
            post(() -> gameOverListener.onGameOver(score));
        }
    }

    private void publishScoreIfNeeded() {
        if (onlineMode && scoreChangeListener != null && score != lastPublishedScore) {
            lastPublishedScore = score;
            post(() -> scoreChangeListener.onScoreChanged(score));
        }
    }

    protected boolean timeCountAndNewCycleJudge() {
        cycleTime += timeInterval;
        if (cycleTime >= cycleDuration) {
            cycleTime %= cycleDuration;
            return true;
        }
        return false;
    }

    protected abstract void checkDifficultyIncrease();

    protected abstract void applyDifficultyAdjustments(AbstractEnemy enemy);

    protected abstract int getBossHp();

    protected abstract boolean shouldSpawnBoss();

    protected abstract AbstractEnemy createEnemyByGameState();

    protected void doCheckDifficultyIncrease() {
        if (time - lastDifficultyIncreaseTime >= difficultyIncreaseInterval) {
            increaseDifficulty();
            lastDifficultyIncreaseTime = time;
        }
    }

    protected void increaseDifficulty() {
        enemyMaxNumber += 1;
        mobEnemyHpMultiplier *= 1.05;
        mobEnemySpeedMultiplier *= 1.05;
        eliteEnemyProbability = Math.min(eliteEnemyProbability + 0.05, 0.8);
        bossSpawnThreshold += 100;
    }

    protected void doApplyDifficultyAdjustments(AbstractEnemy enemy) {
        if (enemy instanceof MobEnemy) {
            int newHp = (int) (enemy.getHp() * mobEnemyHpMultiplier);
            enemy.setHp(newHp);
        }
    }

    protected void shootAction() {
        for (AbstractEnemy enemy : enemyAircrafts) {
            enemyBullets.addAll(enemy.shoot());
        }
        heroBullets.addAll(heroAircraft.shoot());
    }

    protected void bulletsMoveAction() {
        for (BaseBullet b : heroBullets) {
            b.forward();
        }
        for (BaseBullet b : enemyBullets) {
            b.forward();
        }
    }

    protected void aircraftsMoveAction() {
        for (AbstractEnemy e : enemyAircrafts) {
            e.forward();
        }
    }

    protected void propsMoveAction() {
        for (AbstractProp p : props) {
            p.forward();
        }
    }

    protected void crashCheckAction() {
        for (BaseBullet bullet : enemyBullets) {
            if (bullet.notValid() || heroAircraft.notValid()) {
                continue;
            }
            if (heroAircraft.crash(bullet)) {
                heroAircraft.decreaseHp(bullet.getPower());
                bullet.vanish();
            }
        }

        for (BaseBullet bullet : heroBullets) {
            if (bullet.notValid()) {
                continue;
            }
            for (AbstractEnemy enemy : enemyAircrafts) {
                if (enemy.notValid()) {
                    continue;
                }
                if (enemy.crash(bullet)) {
                    enemy.decreaseHp(bullet.getPower());
                    bullet.vanish();
                    if (musicOn) {
                        AudioCenter.get().playSfx(AudioCenter.SfxType.HIT);
                    }
                    if (enemy.notValid()) {
                        if (enemy instanceof MobEnemy) {
                            score += 30;
                        } else if (enemy instanceof EliteEnemy) {
                            score += 50;
                        } else if (enemy instanceof SuperEliteEnemy) {
                            score += 80;
                        } else if (enemy instanceof BossEnemy) {
                            score += 120;
                            bossActive = false;
                            if (musicOn) {
                                AudioCenter.get().playBgm(AudioCenter.BgmType.GAME);
                            }
                            BossEnemy boss = (BossEnemy) enemy;
                            props.addAll(boss.dropMultipleProps());
                        }
                        if (!(enemy instanceof BossEnemy)) {
                            AbstractProp prop = enemy.dropProp();
                            if (prop != null) {
                                props.add(prop);
                            }
                        }
                    }
                }
                if (enemy.crash(heroAircraft) || heroAircraft.crash(enemy)) {
                    enemy.vanish();
                    heroAircraft.decreaseHp(Integer.MAX_VALUE);
                }
            }
        }

        Iterator<AbstractProp> it = props.iterator();
        while (it.hasNext()) {
            AbstractProp prop = it.next();
            if (prop.notValid() || heroAircraft.notValid()) {
                continue;
            }
            if (prop.crash(heroAircraft)) {
                if (prop instanceof BombProp) {
                    BombProp bomb = (BombProp) prop;
                    for (AbstractEnemy e : enemyAircrafts) {
                        if (e instanceof edu.hitsz.observer.Observer) {
                            bomb.addObserver((edu.hitsz.observer.Observer) e);
                        }
                    }
                    for (BaseBullet b : enemyBullets) {
                        if (b instanceof edu.hitsz.observer.Observer) {
                            bomb.addObserver((edu.hitsz.observer.Observer) b);
                        }
                    }
                }
                if (prop instanceof BombProp && musicOn) {
                    AudioCenter.get().playSfx(AudioCenter.SfxType.BOMB);
                } else if (musicOn) {
                    AudioCenter.get().playSfx(AudioCenter.SfxType.SUPPLY);
                }
                prop.activate(heroAircraft);
                prop.vanish();
                it.remove();
            }
        }
    }

    protected void postProcessAction() {
        enemyBullets.removeIf(AbstractFlyingObject::notValid);
        heroBullets.removeIf(AbstractFlyingObject::notValid);
        enemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        props.removeIf(AbstractFlyingObject::notValid);
    }

    protected void drawFrame() {
        Canvas canvas = holder.lockCanvas();
        if (canvas == null) {
            return;
        }
        try {
            drawGame(canvas);
        } finally {
            holder.unlockCanvasAndPost(canvas);
        }
    }

    protected void drawGame(Canvas canvas) {
        int w = GameConfig.WINDOW_WIDTH;
        int h = GameConfig.WINDOW_HEIGHT;

        canvas.drawColor(Color.BLACK);

        Bitmap bg = getBackgroundBitmap();
        if (bg != null) {
            Rect dst1 = new Rect(0, backGroundTop - h, w, backGroundTop);
            Rect dst2 = new Rect(0, backGroundTop, w, backGroundTop + h);
            canvas.drawBitmap(bg, null, dst1, null);
            canvas.drawBitmap(bg, null, dst2, null);
        }
        backGroundTop += 1;
        if (backGroundTop >= h) {
            backGroundTop = 0;
        }

        drawObjects(canvas, enemyBullets);
        drawObjects(canvas, heroBullets);
        drawObjects(canvas, props);
        drawObjects(canvas, enemyAircrafts);

        Bitmap heroImg = ImageManager.HERO_IMAGE;
        if (heroImg != null && !localPlayerDead) {
            canvas.drawBitmap(heroImg,
                    heroAircraft.getLocationX() - heroImg.getWidth() / 2f,
                    heroAircraft.getLocationY() - heroImg.getHeight() / 2f, null);
        }

        int textOffsetY = 80;
        canvas.drawText("SCORE:" + score, 20, 50 + textOffsetY, scorePaint);
        canvas.drawText("LIFE:" + Math.max(heroAircraft.getHp(), 0), 20, 90 + textOffsetY, scorePaint);
        canvas.drawText("BOSS:" + bossSpawnCount + "/5", 20, 130 + textOffsetY, scorePaint);

        if (onlineMode) {
            canvas.drawText("RIVAL:" + rivalScore, 20, 170 + textOffsetY, scorePaint);
            canvas.drawText("STATUS:" + onlineStatusText, 20, 210 + textOffsetY, scorePaint);
        }

        if (bossActive) {
            canvas.drawText("BOSS ALERT!", w / 2f - 80, 50 + textOffsetY, scorePaint);
        }
        if (onlineMode && localPlayerDead) {
            canvas.drawText("WAITING...", w / 2f - 80, h / 2f, scorePaint);
        }
    }

    protected Bitmap getBackgroundBitmap() {
        if (GameConstants.DIFFICULTY_EASY.equals(difficulty)) {
            return ImageManager.BACKGROUND_IMAGE_EASY;
        }
        if (GameConstants.DIFFICULTY_NORMAL.equals(difficulty)) {
            return ImageManager.BACKGROUND_IMAGE_NORMAL;
        }
        return ImageManager.BACKGROUND_IMAGE_HARD;
    }

    protected void drawObjects(Canvas canvas, List<? extends AbstractFlyingObject> objects) {
        for (AbstractFlyingObject obj : objects) {
            Bitmap img = obj.getImage();
            if (img != null) {
                canvas.drawBitmap(img,
                        obj.getLocationX() - img.getWidth() / 2f,
                        obj.getLocationY() - img.getHeight() / 2f, null);
            }
        }
    }
}
