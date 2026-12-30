package services;

import consts.Cmd;
import consts.ConstGame;
import models.Player;
import network.Message;

import java.io.IOException;

/**
 * Handles NPC dialogs and shops aligned with `npc_template` and `shop` tables in Hendy.sql.
 */
public class NpcService {
    public void openNpcMenu(Player player, short npcTemplateId) {
        if (player.getSession() == null) return;
        try (Message msg = new Message(Cmd.NPC_MENU)) {
            msg.writer().writeShort(npcTemplateId);
            switch (npcTemplateId) {
                case ConstGame.NPC_BULMA, ConstGame.NPC_DENDE, ConstGame.NPC_APPULE -> {
                    msg.writer().writeUTF("Cửa hàng trang bị và vật phẩm sẵn sàng.");
                    msg.writer().writeByte(2);
                    msg.writer().writeUTF("Mở cửa hàng");
                    msg.writer().writeUTF("Đóng");
                }
                case ConstGame.NPC_URON -> {
                    msg.writer().writeUTF("Uron: Ta có sách võ, sách chưởng và phụ kiện.");
                    msg.writer().writeByte(2);
                    msg.writer().writeUTF("Xem sách kỹ năng");
                    msg.writer().writeUTF("Đóng");
                }
                case ConstGame.NPC_QUY_LAO_KAME -> {
                    msg.writer().writeUTF("Quy Lão Kame: Chăm chỉ luyện tập nhé con.");
                    msg.writer().writeByte(2);
                    msg.writer().writeUTF("Kiểm tra nhiệm vụ");
                    msg.writer().writeUTF("Đóng");
                }
                case ConstGame.NPC_BO_MONG -> {
                    msg.writer().writeUTF("Bò Mộng: Kiểm tra thành tựu và nhiệm vụ hàng ngày.");
                    msg.writer().writeByte(2);
                    msg.writer().writeUTF("Thành tựu");
                    msg.writer().writeUTF("Đóng");
                }
                default -> {
                    msg.writer().writeUTF("Trưởng lão: Hãy bảo vệ hành tinh của con.");
                    msg.writer().writeByte(2);
                    msg.writer().writeUTF("Nhiệm vụ hiện tại");
                    msg.writer().writeUTF("Đóng");
                }
            }
            player.getSession().sendMessage(new Message(msg.command, msg.getData()));
        } catch (IOException ignored) {
        }
    }

    public void confirmNpcMenu(Player player, short npcTemplateId, byte selectIndex) {
        if (player.getSession() == null) return;
        String reply;
        if ((npcTemplateId == ConstGame.NPC_BULMA || npcTemplateId == ConstGame.NPC_DENDE || npcTemplateId == ConstGame.NPC_APPULE)
                && selectIndex == 0) {
            if (player.gold >= 100 && player.hasFreeBagSlot()) {
                player.gold -= 100;
                player.inventory.add(new Player.ItemStack((short) 13, 1, "[]"));
                reply = "Đã mua 1x Đậu thần cấp 1.";
            } else {
                reply = "Không đủ vàng hoặc hành trang đã đầy.";
            }
        } else {
            reply = "Nhiệm vụ #" + player.taskId + " (bước " + player.taskIndex + ", tiến độ " + player.taskCount + ").";
        }
        try (Message msg = new Message(Cmd.SERVER_MESSAGE)) {
            msg.writer().writeUTF(reply);
            player.getSession().sendMessage(new Message(msg.command, msg.getData()));
        } catch (IOException ignored) {
        }
    }
}
