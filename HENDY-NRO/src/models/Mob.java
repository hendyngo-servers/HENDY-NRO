package models;

import consts.ConstGame;

/**
 * Enemy mob instance living inside a specific map Zone.
 */
public class Mob {
    public final int instanceId;
    public final short templateId;
    public final String name;
    public final int maxHp;
    public final int damage;
    public final short spawnX;
    public final short spawnY;

    public volatile int hp;
    public short x;
    public short y;
    public volatile boolean alive = true;
    public volatile long lastDeathMs = 0L;

    public Mob(int instanceId, short templateId, String name, int maxHp, int damage, short x, short y) {
        this.instanceId = instanceId;
        this.templateId = templateId;
        this.name = name;
        this.maxHp = Math.max(1, maxHp);
        this.hp = this.maxHp;
        this.damage = Math.max(1, damage);
        this.spawnX = x;
        this.spawnY = y;
        this.x = x;
        this.y = y;
    }

    /**
     * Applies damage to this mob and returns true if this hit defeated it.
     */
    public synchronized boolean takeDamage(int amount, long nowMs) {
        if (!alive || amount <= 0) return false;
        hp = Math.max(0, hp - amount);
        if (hp == 0) {
            alive = false;
            lastDeathMs = nowMs;
            return true;
        }
        return false;
    }

    /**
     * Respawns the mob if the configured respawn cooldown has elapsed.
     */
    public synchronized boolean tryRespawn(long nowMs) {
        if (alive) return false;
        if (nowMs - lastDeathMs >= ConstGame.MOB_RESPAWN_MS) {
            hp = maxHp;
            x = spawnX;
            y = spawnY;
            alive = true;
            return true;
        }
        return false;
    }
}
