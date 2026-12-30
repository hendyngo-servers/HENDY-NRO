package nromilk.boss.list_boss.halloween;

import com.girlkun.models.Bosss.Boss;
import com.girlkun.models.Bosss.BossID;
import com.girlkun.models.Bosss.BossStatus;
import com.girlkun.models.Bosss.BossesData;
import com.girlkun.models.map.ItemMap;
import com.girlkun.models.player.Player;
import com.girlkun.services.EffectSkillService;
import com.girlkun.services.Service;
import com.girlkun.services.TaskService;
import com.girlkun.utils.Util;
import java.util.Random;

/**
 *
 * @author Administrator
 */
public class Goku extends Boss{
    public Goku() throws Exception {
        super(BossID.GOKU, BossesData.GOKU, BossesData.GOKU_2, BossesData.GOKU_3);
    }
   
    @Override
    public void reward(Player plKill) {
        
        int[] itemDos = new int[]{556, 560, 564, 565, 566, 567, 561};
        int[] itemNR = new int[]{14, 15, 16};
        int randomDo = new Random().nextInt(itemDos.length);
        int itemId = itemNR[2];
        if (Util.isTrue(30, 100)) {
            if (Util.isTrue(15, 100)) {
                Service.gI().dropItemMap(this.zone, Util.ratiItem(zone, itemDos[randomDo], 1, this.location.x, this.zone.map.yPhysicInTop(this.location.x,
            this.location.y - 24), plKill.id));
            } else {
                ItemMap it = new ItemMap(this.zone, itemId, 1, this.location.x, this.zone.map.yPhysicInTop(this.location.x,
                        this.location.y - 24), plKill.id);
                Service.getInstance().dropItemMap(this.zone, it);
            }
        }
        plKill.achievement.plusCount(5);
        TaskService.gI().checkDoneTaskKillBoss(plKill, this);
    }
    @Override
    public void active() {
        super.active(); //To change body of generated methods, choose Tools | Templates.
        if(Util.canDoWithTime(st, 3600000)){
            this.chat("Đã hết thời gian chờ 1 tiếng, Boss sẽ tự động reset");
            this.changeStatus(BossStatus.LEAVE_MAP);
        }
    }

    @Override
    public void joinMap() {
        super.joinMap(); //To change body of generated methods, choose Tools | Templates.
        st= System.currentTimeMillis();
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
