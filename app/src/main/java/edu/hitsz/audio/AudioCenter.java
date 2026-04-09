package edu.hitsz.audio;

import android.content.Context;
import android.content.res.Resources;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Build;

import java.util.EnumMap;

/**
 * 音频管理封装：
 * - MediaPlayer：播放游戏BGM与Boss BGM
 * - SoundPool：播放短促音效（命中/爆炸/炸弹等）
 *
 * 说明：音频资源通过资源名动态查找（res/raw 下的文件名），避免缺失资源导致编译失败。
 * 你只需要在 app/src/main/res/raw/ 放入对应文件即可，例如：
 * - bgm.wav / bgm.mp3
 * - bgm_boss.wav / bgm_boss.mp3
 * - sfx_hit.wav
 * - sfx_explosion.wav
 * - sfx_bomb.wav
 */
public final class AudioCenter {

    public enum BgmType {
        GAME("bgm"),
        BOSS("bgm_boss");

        final String resName;
        BgmType(String resName) { this.resName = resName; }
    }

    public enum SfxType {
        /**
         * 子弹命中（对应 res/raw/bullet_hit.*）
         */
        HIT("bullet_hit"),
        /**
         * 爆炸（对应 res/raw/bomb_explosion.*）
         */
        EXPLOSION("bomb_explosion"),
        /**
         * 炸弹道具触发（这里复用爆炸音效）
         */
        BOMB("bomb_explosion"),
        /**
         * 拾取道具（对应 res/raw/get_supply.*）
         */
        SUPPLY("get_supply"),
        /**
         * 游戏结束（对应 res/raw/game_over.*）
         */
        GAME_OVER("game_over");

        final String resName;
        SfxType(String resName) { this.resName = resName; }
    }

    private static volatile AudioCenter instance;

    public static AudioCenter get() {
        if (instance == null) {
            synchronized (AudioCenter.class) {
                if (instance == null) instance = new AudioCenter();
            }
        }
        return instance;
    }

    private Context appContext;
    private boolean musicEnabled = true;

    private MediaPlayer bgmPlayer;
    private BgmType currentBgm;

    private SoundPool soundPool;
    private final EnumMap<SfxType, Integer> sfxIds = new EnumMap<>(SfxType.class);

    private AudioCenter() {}

    public void init(Context context) {
        if (context == null) return;
        if (appContext != null) return;
        appContext = context.getApplicationContext();
        initSoundPool();
        preloadSfx();
    }

    public void setMusicEnabled(boolean enabled) {
        musicEnabled = enabled;
        if (!musicEnabled) {
            stopBgm();
        } else if (currentBgm != null) {
            playBgm(currentBgm);
        }
    }

    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    public void playBgm(BgmType type) {
        if (appContext == null || type == null) return;
        currentBgm = type;
        if (!musicEnabled) return;

        int resId = getRawResId(type.resName);
        if (resId == 0) return;

        if (bgmPlayer != null) {
            try {
                if (bgmPlayer.isPlaying()) bgmPlayer.stop();
            } catch (IllegalStateException ignored) {
                // ignore
            }
            try {
                bgmPlayer.release();
            } catch (Exception ignored) {
                // ignore
            }
            bgmPlayer = null;
        }

        bgmPlayer = MediaPlayer.create(appContext, resId);
        if (bgmPlayer == null) return;
        bgmPlayer.setLooping(true);
        try {
            bgmPlayer.start();
        } catch (IllegalStateException ignored) {
            // ignore
        }
    }

    public void pauseBgm() {
        if (bgmPlayer == null) return;
        try {
            if (bgmPlayer.isPlaying()) bgmPlayer.pause();
        } catch (IllegalStateException ignored) {
            // ignore
        }
    }

    public void resumeBgm() {
        if (!musicEnabled) return;
        if (bgmPlayer == null) {
            if (currentBgm != null) playBgm(currentBgm);
            return;
        }
        try {
            bgmPlayer.start();
        } catch (IllegalStateException ignored) {
            // ignore
        }
    }

    public void stopBgm() {
        if (bgmPlayer == null) return;
        try {
            bgmPlayer.stop();
        } catch (IllegalStateException ignored) {
            // ignore
        }
        try {
            bgmPlayer.release();
        } catch (Exception ignored) {
            // ignore
        }
        bgmPlayer = null;
    }

    public void playSfx(SfxType type) {
        if (appContext == null || soundPool == null || type == null) return;
        if (!musicEnabled) return;

        Integer id = sfxIds.get(type);
        if (id == null || id == 0) return;
        soundPool.play(id, 1f, 1f, 1, 0, 1f);
    }

    public void release() {
        stopBgm();
        if (soundPool != null) {
            try {
                soundPool.release();
            } catch (Exception ignored) {
                // ignore
            }
            soundPool = null;
        }
        sfxIds.clear();
        appContext = null;
        currentBgm = null;
    }

    private void initSoundPool() {
        if (soundPool != null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            soundPool = new SoundPool.Builder()
                    .setMaxStreams(6)
                    .setAudioAttributes(attrs)
                    .build();
        } else {
            //noinspection deprecation
            soundPool = new SoundPool(6, android.media.AudioManager.STREAM_MUSIC, 0);
        }
    }

    private void preloadSfx() {
        if (appContext == null || soundPool == null) return;
        for (SfxType t : SfxType.values()) {
            int resId = getRawResId(t.resName);
            if (resId == 0) {
                sfxIds.put(t, 0);
            } else {
                int id = soundPool.load(appContext, resId, 1);
                sfxIds.put(t, id);
            }
        }
    }

    private int getRawResId(String resName) {
        if (appContext == null || resName == null) return 0;
        Resources res = appContext.getResources();
        return res.getIdentifier(resName, "raw", appContext.getPackageName());
    }
}

