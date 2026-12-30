package consts;

/**
 * Core gameplay constants aligned with the real `hendy` schema (Hendy.sql).
 */
public final class ConstGame {
    private ConstGame() {}

    public static final String SERVER_NAME = "HENDY-NRO";
    public static final String SERVER_VERSION = "1.0.0";

    // Planets / nclass IDs (from `nclass`: 0=Trái đất, 1=Namếc, 2=Xayda)
    public static final byte PLANET_EARTH = 0;
    public static final byte PLANET_NAMEK = 1;
    public static final byte PLANET_SAIYAN = 2;

    // Account Role values (from `account`: role defaults to -1, is_admin=1 marks admin)
    public static final int ROLE_PLAYER = -1;
    public static final int ROLE_MOD = 0;
    public static final int ROLE_ADMIN = 1;

    // Starter NPC IDs (from `npc_template` in Hendy.sql)
    public static final short NPC_ONG_GOHAN = 0;
    public static final short NPC_ONG_PARAGUS = 1;
    public static final short NPC_ONG_MOORI = 2;
    public static final short NPC_RUONG_DO = 3;
    public static final short NPC_DAU_THAN = 4;
    public static final short NPC_BULMA = 7;
    public static final short NPC_DENDE = 8;
    public static final short NPC_APPULE = 9;
    public static final short NPC_QUY_LAO_KAME = 13;
    public static final short NPC_TRUONG_LAO_GURU = 14;
    public static final short NPC_KING_VEGETA = 15;
    public static final short NPC_URON = 16;
    public static final short NPC_BO_MONG = 17;

    // Inventory & Zone Bounds
    public static final int MAX_BAG_SLOTS = 20;
    public static final int MAX_BOX_SLOTS = 20;
    public static final int MAX_BODY_SLOTS = 11;
    public static final int DEFAULT_ZONES_PER_MAP = 14;
    public static final int DEFAULT_MAX_PLAYER_PER_ZONE = 15;

    // Timing (milliseconds)
    public static final long GAME_TICK_MS = 100L;
    public static final long MOB_RESPAWN_MS = 5_000L;
    public static final long ITEM_EXPIRE_MS = 45_000L;
    public static final long SESSION_TIMEOUT_MS = 60_000L;
    public static final int MAX_MOVE_DELTA_X = 260;
    public static final int MAX_MOVE_DELTA_Y = 260;

    // XOR Handshake Key
    public static final String DEFAULT_SESSION_KEY = "HENDY_NRO_KEY";
}
