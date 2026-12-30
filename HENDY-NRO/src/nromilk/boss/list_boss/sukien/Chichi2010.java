package nromilk.boss.list_boss.sukien;

import com.girlkun.models.Bosss.Boss;
import com.girlkun.models.Bosss.BossID;
import com.girlkun.models.Bosss.BossStatus;
import com.girlkun.models.Bosss.BossesData;
import com.girlkun.models.item.Item;
import com.girlkun.models.map.ItemMap;
import com.girlkun.models.player.Player;
import com.girlkun.services.EffectSkillService;
import com.girlkun.services.Service;
import com.girlkun.services.TaskService;
import com.girlkun.utils.Util;

/**
 *
 * @author Administrator
 */
public class Chichi2010 extends Boss {

    public Chichi2010() throws Exception {
        super(BossID.CHICHI2010, BossesData.CHICHI2010);
    }
    
    @Override
    public void active() {
        super.active(); //To change body of generated methods, choose Tools | Templates.
        if (Util.canDoWithTime(st, 3600000)) {
            this.chat("Đã hết thời gian chờ 1 tiếng, Boss sẽ tự động reset");
            this.changeStatus(BossStatus.LEAVE_MAP);
        }
    }
    
    @Override
    public void reward(Player plKill) {
        if (Util.isTrue(35, 100)) {
            ItemMap it = new ItemMap(this.zone, 1042, 1, this.location.x, this.zone.map.yPhysicInTop(this.location.x,
            this.location.y - 24), plKill.id);
            it.options.add(new Item.ItemOption(50, Util.nextInt(25, 35)));
            it.options.add(new Item.ItemOption(77, Util.nextInt(25, 35)));
            it.options.add(new Item.ItemOption(103, Util.nextInt(25, 35)));
            it.options.add(new Item.ItemOption(5, Util.nextInt(5, 10)));
            it.options.add(new Item.ItemOption(226, Util.nextInt(5, 18)));
            if (Util.isTrue(90, 100)) { // 80% có option 93
                it.options.add(new Item.ItemOption(93, Util.nextInt(1, 7)));
            }
            Service.getInstance().dropItemMap(this.zone, it);
        } else if (Util.isTrue(60, 100)) {
            ItemMap it = new ItemMap(this.zone, 1128, 1, this.location.x, this.zone.map.yPhysicInTop(this.location.x,
            this.location.y - 24), plKill.id);
            Service.getInstance().dropItemMap(this.zone, it);
        } else {
            ItemMap it = new ItemMap(this.zone, 561, 1, this.location.x, this.zone.map.yPhysicInTop(this.location.x,
            this.location.y - 24), plKill.id);
            it.options.add(new Item.ItemOption(14, Util.nextInt(15, 18)));
            it.options.add(new Item.ItemOption(21, Util.nextInt(15, 18)));
            Service.getInstance().dropItemMap(this.zone, it);
        }
        plKill.achievement.plusCount(5);
        TaskService.gI().checkDoneTaskKillBoss(plKill, this);
    } 

    @Override
    public void joinMap() {
        super.joinMap(); //To change body of generated methods, choose Tools | Templates.
        st = System.currentTimeMillis();
    }
    private long st;

    @Override
    public int injured(Player plAtt, int damage, boolean piercing, boolean isMobAttack) {
        if (!this.isDie()) {
            if (!piercing && Util.isTrue(10, 100)) {
                this.chat("Xí hụt");
                return 0;
            }
            damage = this.nPoint.subDameInjureWithDeff(damage);
            if (!piercing && effectSkill.isShielding) {
                if (damage > nPoint.hpMax) {
                    EffectSkillService.gI().breakShield(this);
                }
                damage = 1;
            }
            if (damage >= 20000000) {
                damage = 20000000;
            }
            this.nPoint.subHP(damage);
            if (isDie()) {
                this.setDie(plAtt);
                die(plAtt);
            }
            return damage;
        } else {
            return 0;
        }
    }
}
