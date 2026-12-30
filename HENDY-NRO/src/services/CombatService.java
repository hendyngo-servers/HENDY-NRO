package services;

import consts.Cmd;
import models.Mob;
import models.Player;
import models.Zone;
import network.Message;

import java.io.IOException;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Resolves skill execution, critical hit rolls, mob defeat, and potential rewards.
 */
public class CombatService {
    private final PlayerService playerService;
    private final ItemService itemService;

    public CombatService(PlayerService playerService, ItemService itemService) {
        this.playerService = playerService;
        this.itemService = itemService;
    }

    public int calculateDamage(Player attacker, int skillPercent, boolean critical) {
        int base = Math.max(1, attacker.damage) * Math.max(100, skillPercent) / 100;
        int variance = ThreadLocalRandom.current().nextInt(92, 109);
        int dmg = base * variance / 100;
        return critical ? dmg * 2 : Math.max(1, dmg);
    }

    public void handleAttackMob(Player player, int mobInstanceId) {
        Zone zone = player.getZone();
        if (zone == null || player.isDead()) return;

        Mob mob = zone.getMob(mobInstanceId);
        if (mob == null || !mob.alive) return;

        long now = System.currentTimeMillis();
        int manaCost = player.selectedSkillId == 0 ? 1 : 8;
        int coolDownMs = player.selectedSkillId == 0 ? 450 : 1100;
        int skillPercent = player.selectedSkillId == 0 ? 100 : 145;

        if (player.mp < manaCost) return;
        if (!player.canUseSkill(player.selectedSkillId, now, coolDownMs)) return;

        player.mp -= manaCost;
        player.markSkillUsed(player.selectedSkillId, now);

        boolean crit = ThreadLocalRandom.current().nextInt(100) < Math.max(1, player.crit);
        int damage = calculateDamage(player, skillPercent, crit);
        boolean defeated = mob.takeDamage(damage, now);

        try (Message hpMsg = new Message(Cmd.MOB_HP_UPDATE)) {
            hpMsg.writer().writeByte(mob.instanceId);
            hpMsg.writer().writeInt(mob.hp);
            hpMsg.writer().writeInt(damage);
            hpMsg.writer().writeBoolean(crit);
            zone.broadcast(hpMsg, -1);
        } catch (IOException ignored) {
        }

        if (defeated) {
            long reward = Math.max(15L, mob.maxHp / 2L);
            player.addPower(reward);
            itemService.tryDropMobLoot(zone, mob, player.id, now);
            try (Message dieMsg = new Message(Cmd.MOB_DIE)) {
                dieMsg.writer().writeByte(mob.instanceId);
                dieMsg.writer().writeInt(player.id);
                dieMsg.writer().writeLong(reward);
                zone.broadcast(dieMsg, -1);
            } catch (IOException ignored) {
            }
            playerService.syncStats(player);
        }
    }
}
