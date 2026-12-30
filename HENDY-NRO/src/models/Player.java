package models;

import consts.ConstGame;
import network.Session;

import java.util.ArrayList;
import java.util.List;

/**
 * Runtime player character state mapped directly to the 46-column `player` table in Hendy.sql.
 */
public class Player {
    public record ItemStack(short templateId, int quantity, String optionsJson) {}
    public record LearnedSkill(short skillId, byte point, long lastUsedMs) {}

    public int id;
    public int accountId;
    public String name;
    public int head = 28;
    public byte gender;
    public boolean haveTennisSpaceShip;
    public int clanIdSv1 = -1;
    public int clanIdSv2 = -1;

    // Decoded from `data_inventory`: [gold, gem, ruby, ...]
    public long gold = 2000;
    public int gem = 100;
    public int ruby = 0;

    // Decoded from `data_point`: [limitPower, power, potential, stamina, maxStamina, hp, mp, dame, def, crit, ...]
    public int limitPower = 0;
    public long power = 2000;
    public long potential = 2000;
    public int stamina = 1000;
    public int maxStamina = 1000;
    public int hp = 200;
    public int maxHp = 200;
    public int mp = 100;
    public int maxMp = 100;
    public int damage = 15;
    public int defense = 0;
    public byte crit = 1;

    // Decoded from `data_location`: [mapId, x, y]
    public short mapId = 0;
    public byte zoneId = 0;
    public short x = 300;
    public short y = 336;

    // Decoded from `data_task`: [taskId, taskIndex, count]
    public short taskId = 0;
    public byte taskIndex = 0;
    public int taskCount = 0;

    // Raw JSON columns preserved for full round-trip persistence with `player` table
    public String dataMagicTree = "[1,5,0,0,0]";
    public String itemsBodyJson = "[]";
    public String itemsBagJson = "[]";
    public String itemsBoxJson = "[]";
    public String itemsBoxLuckyRoundJson = "[]";
    public String friendsJson = "[]";
    public String enemiesJson = "[]";
    public String dataIntrinsicJson = "[]";
    public String dataItemTimeJson = "[]";
    public String dataMabuEggJson = "[]";
    public String dataCharmJson = "[]";
    public String skillsJson = "[]";
    public String skillsShortcutJson = "[]";
    public String petJson = "[]";
    public String dataBlackBallJson = "[]";
    public String dataSideTaskJson = "[]";
    public String dataCardJson = "[]";
    public String billDataJson = "[]";
    public String dataItemTimeSieuCapJson = "[]";
    public String infoPhoBanJson = "[]";
    public String dataMayDoJson = "[]";
    public String infoAchievementJson = "[]";
    public String dataCaiTrangSendJson = "[]";
    public String dataBinhCanJson = "[]";
    public String itemEventJson = "[]";
    public String itemDoanJson = "[]";

    // Extra scalar columns in `hendy.player`
    public int violate = 0;
    public int pointPvp = 0;
    public int nguHanhSonPoint = 0;
    public int khiGas = 0;
    public byte capcs = 0;
    public byte capTT = 0;
    public long muaTv = 0;

    public short selectedSkillId = 0;
    public final List<ItemStack> inventory = new ArrayList<>();
    public final List<ItemStack> equipment = new ArrayList<>();
    public final List<LearnedSkill> skills = new ArrayList<>();

    private transient Session session;
    private transient Zone zone;

    public Session getSession() { return session; }
    public void setSession(Session session) { this.session = session; }
    public Zone getZone() { return zone; }
    public void setZone(Zone zone) { this.zone = zone; }

    public int getClanIdForServer(int serverId) {
        return serverId == 2 ? clanIdSv2 : clanIdSv1;
    }

    public void setClanIdForServer(int serverId, int clanId) {
        if (serverId == 2) this.clanIdSv2 = clanId;
        else this.clanIdSv1 = clanId;
    }

    public String encodeInventoryJson() {
        return "[" + gold + "," + gem + "," + ruby + ",0,0]";
    }

    public String encodeLocationJson() {
        return "[" + mapId + "," + x + "," + y + "]";
    }

    public String encodePointJson() {
        return "[" + limitPower + "," + power + "," + potential + "," + stamina + "," + maxStamina + ","
                + hp + "," + maxHp + "," + damage + "," + defense + "," + crit + "," + mp + "," + maxMp + "]";
    }

    public String encodeTaskJson() {
        return "[" + taskId + "," + taskIndex + "," + taskCount + "]";
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public boolean hasFreeBagSlot() {
        return inventory.size() < ConstGame.MAX_BAG_SLOTS;
    }

    public void addPower(long amount) {
        if (amount <= 0) return;
        this.power += amount;
        this.potential += amount;
    }

    public void restoreFull() {
        this.hp = this.maxHp;
        this.mp = this.maxMp;
    }

    public void clampPosition(short newX, short newY) {
        int dx = newX - this.x;
        int dy = newY - this.y;
        if (Math.abs(dx) > ConstGame.MAX_MOVE_DELTA_X) {
            newX = (short) (this.x + (dx > 0 ? ConstGame.MAX_MOVE_DELTA_X : -ConstGame.MAX_MOVE_DELTA_X));
        }
        if (Math.abs(dy) > ConstGame.MAX_MOVE_DELTA_Y) {
            newY = (short) (this.y + (dy > 0 ? ConstGame.MAX_MOVE_DELTA_Y : -ConstGame.MAX_MOVE_DELTA_Y));
        }
        this.x = (short) Math.max(0, newX);
        this.y = (short) Math.max(0, newY);
    }

    public boolean canUseSkill(short skillId, long nowMs, int coolDownMs) {
        for (LearnedSkill s : skills) {
            if (s.skillId() == skillId) {
                return nowMs - s.lastUsedMs() >= coolDownMs;
            }
        }
        return false;
    }

    public void markSkillUsed(short skillId, long nowMs) {
        for (int i = 0; i < skills.size(); i++) {
            LearnedSkill s = skills.get(i);
            if (s.skillId() == skillId) {
                skills.set(i, new LearnedSkill(s.skillId(), s.point(), nowMs));
                return;
            }
        }
    }
}
