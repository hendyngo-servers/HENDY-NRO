package nromilk.boss.list_boss.trungthu;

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
import java.util.Random;

/**
 * @@Stole By MITCHIKEN ZALO 0358689793
 */
public class ThoDaiCa extends Boss {

    public ThoDaiCa() throws Exception {
        super(BossID.THO_DAI_CA, BossesData.THO_DAI_CA);
    }

    @Override
    public void reward(Player plKill) {
        if (Util.isTrue(5, 100)) {
            Service.gI().dropItemMap(this.zone, Util.ratiItem(zone, 457, 1, this.location.x + 10, this.zone.map.yPhysicInTop(this.location.x, this.location.y - 24), -1));
            Service.gI().dropItemMap(this.zone, Util.ratiItem(zone, 457, 1, this.location.x + 25, this.zone.map.yPhysicInTop(this.location.x, this.location.y - 24), -1));
            Service.gI().dropItemMap(this.zone, Util.ratiItem(zone, 457, 1, this.location.x + 40, this.zone.map.yPhysicInTop(this.location.x, this.location.y - 24), -1));
        }
        Service.gI().dropItemMap(this.zone, Util.ratiItem(zone, 462, 1, this.location.x, this.zone.map.yPhysicInTop(this.location.x, this.location.y - 24), -1));
        Service.gI().dropItemMap(this.zone, Util.ratiItem(zone, 462, 1, this.location.x + 15, this.zone.map.yPhysicInTop(this.location.x, this.location.y - 24), -1));
        Service.gI().dropItemMap(this.zone, Util.ratiItem(zone, 462, 1, this.location.x + 30, this.zone.map.yPhysicInTop(this.location.x, this.location.y - 24), -1));
        Service.gI().dropItemMap(this.zone, Util.ratiItem(zone, 462, 1, this.location.x + 45, this.zone.map.yPhysicInTop(this.location.x, this.location.y - 24), -1));
        Service.gI().dropItemMap(this.zone, Util.ratiItem(zone, 462, 1, this.location.x + 60, this.zone.map.yPhysicInTop(this.location.x, this.location.y - 24), -1));
        Service.gI().dropItemMap(this.zone, Util.ratiItem(zone, 462, 1, this.location.x + 75, this.zone.map.yPhysicInTop(this.location.x, this.location.y - 24), -1));
        Service.gI().dropItemMap(this.zone, Util.ratiItem(zone, 462, 1, this.location.x - 15, this.zone.map.yPhysicInTop(this.location.x, this.location.y - 24), -1));
        Service.gI().dropItemMap(this.zone, Util.ratiItem(zone, 462, 1, this.location.x - 30, this.zone.map.yPhysicInTop(this.location.x, this.location.y - 24), -1));
        Service.gI().dropItemMap(this.zone, Util.ratiItem(zone, 462, 1, this.location.x -45, this.zone.map.yPhysicInTop(this.location.x, this.location.y - 24), -1));
        
        plKill.achievement.plusCount(5);
        TaskService.gI().checkDoneTaskKillBoss(plKill, this);
    }
    @Override
    public void active() {
        super.active(); //To change body of generated methods, choose Tools | Templates.
        if (Util.canDoWithTime(st, 3600000)) {
            this.changeStatus(BossStatus.LEAVE_MAP);
            this.chat("Đã hết thời gian chờ 1 tiếng, Boss sẽ tự động reset");
        }
    }
     
    @Override
    public void joinMap() {
        super.joinMap(); //To change body of generated methods, choose Tools | Templates.
        st = System.currentTimeMillis();
    }
    private long st;
    
    @Override
    public int injured(Player plAtt, int damage, boolean piercing, boolean isMobAttack) {
        if (Util.isTrue(30, 100) && plAtt != null) {//tỉ lệ hụt của thiên sứ
            Util.isTrue(this.nPoint.tlNeDon, 100000);
            if (Util.isTrue(1, 100)) {
            }
            damage = 0;

        }
        if (!this.isDie()) {
            if (!piercing && Util.isTrue(this.nPoint.tlNeDon, 1)) {
                this.chat("Xí hụt");
                return 0;
            }
            damage = this.nPoint.subDameInjureWithDeff(damage);
            if (!piercing && effectSkill.isShielding) {
                if (damage > nPoint.hpMax) {
                    EffectSkillService.gI().breakShield(this);
                }
                damage = 5000;
            }
            if (damage >= 5000) {
                damage = 5000;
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
