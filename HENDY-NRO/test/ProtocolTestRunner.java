import consts.Cmd;
import consts.ConstGame;
import models.Mob;
import models.Player;
import network.Message;

import java.nio.charset.StandardCharsets;

/**
 * Dependency-free unit test runner invoked by `ant test`.
 */
public class ProtocolTestRunner {
    public static void main(String[] args) throws Exception {
        testMessageRoundTrip();
        testXorSymmetry();
        testMobDamageAndRespawn();
        testPlayerClampMovementAndJsonEncoding();
        System.out.println("PASS: All 4 HENDY-NRO server unit tests succeeded.");
    }

    private static void testMessageRoundTrip() throws Exception {
        try (Message out = new Message(Cmd.CHAT_MAP)) {
            out.writer().writeInt(42);
            out.writer().writeUTF("Chào Làng Aru");
            try (Message in = new Message(out.command, out.getData())) {
                assertEq(42, in.reader().readInt(), "playerId mismatch");
                assertEq("Chào Làng Aru", in.reader().readUTF(), "chat message mismatch");
            }
        }
    }

    private static void testXorSymmetry() {
        byte[] key = ConstGame.DEFAULT_SESSION_KEY.getBytes(StandardCharsets.UTF_8);
        byte[] plain = "KAME_WAVE".getBytes(StandardCharsets.UTF_8);
        byte[] cipher = new byte[plain.length];
        byte[] decoded = new byte[plain.length];

        for (int i = 0; i < plain.length; i++) {
            cipher[i] = (byte) ((plain[i] & 0xFF) ^ (key[i % key.length] & 0xFF));
            decoded[i] = (byte) ((cipher[i] & 0xFF) ^ (key[i % key.length] & 0xFF));
        }
        assertEq(new String(plain, StandardCharsets.UTF_8), new String(decoded, StandardCharsets.UTF_8), "XOR symmetry failed");
    }

    private static void testMobDamageAndRespawn() {
        Mob mob = new Mob(0, (short) 0, "Mộc nhân", 100, 1, (short) 780, (short) 432);
        boolean died = mob.takeDamage(120, 1000L);
        assertEq(true, died, "mob should die");
        assertEq(false, mob.tryRespawn(2000L), "mob should not respawn early");
        assertEq(true, mob.tryRespawn(1000L + ConstGame.MOB_RESPAWN_MS), "mob should respawn after cooldown");
        assertEq(100, mob.hp, "mob HP should restore to max");
    }

    private static void testPlayerClampMovementAndJsonEncoding() {
        Player p = new Player();
        p.x = 100;
        p.y = 300;
        p.gold = 2000000000L;
        p.gem = 2000000;
        p.ruby = 0;
        p.mapId = 23;
        p.clampPosition((short) 900, (short) 300);
        assertEq((short) (100 + ConstGame.MAX_MOVE_DELTA_X), p.x, "X delta should be clamped");
        assertEq("[2000000000,2000000,0,0,0]", p.encodeInventoryJson(), "inventory JSON mismatch");
        assertEq("[23,360,300]", p.encodeLocationJson(), "location JSON mismatch");
        p.setClanIdForServer(1, 5);
        assertEq(5, p.getClanIdForServer(1), "sv1 clan mismatch");
    }

    private static void assertEq(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + " | expected=" + expected + ", actual=" + actual);
        }
    }
}
