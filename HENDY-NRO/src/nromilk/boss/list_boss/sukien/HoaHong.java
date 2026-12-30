package nromilk.boss.list_boss.sukien;

import com.girlkun.consts.ConstPlayer;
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
public class HoaHong extends Boss {

    public HoaHong() throws Exception {
        super(BossID.HOA_HONG, BossesData.HOA_HONG);
    }
    
    @Override
    public void active() {
        if (this.typePk == ConstPlayer.NON_PK) {
            this.changeToTypePK();
        }
        this.attackButNoMove();
    }
    
    @Override
    public void reward(Player plKill) {
        for (int i = 1; i < 6; i++) {
            ItemMap it = new ItemMap(this.zone, 610, i, this.location.x + i * 15, this.zone.map.yPhysicInTop(this.location.x,
            this.location.y - 24), plKill.id);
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
            if (damage >= 1) {
                damage = 1;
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
