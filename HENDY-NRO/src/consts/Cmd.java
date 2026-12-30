package consts;

/**
 * Binary packet command IDs shared between the HENDY-NRO server and game client.
 */
public final class Cmd {
    private Cmd() {}

    // Handshake & Session
    public static final byte GET_SESSION_ID = -27;
    public static final byte CLIENT_OK = 13;
    public static final byte LOGIN = 0;
    public static final byte REGISTER = 1;
    public static final byte CREATE_PLAYER = -28;
    public static final byte NOT_MAP = -29;
    public static final byte PING = 12;

    // Map & Movement
    public static final byte MAP_INFO = -24;
    public static final byte CHANGE_MAP = -23;
    public static final byte CHANGE_ZONE = 21;
    public static final byte PLAYER_MOVE = -7;
    public static final byte PLAYER_ADD = -5;
    public static final byte PLAYER_REMOVE = -6;
    public static final byte MAP_CLEAR = -22;

    // Stats & Inventory
    public static final byte ME_LOAD_ALL = -30;
    public static final byte ME_LOAD_POINT = -42;
    public static final byte ME_LOAD_HP = 5;
    public static final byte ME_LOAD_MP = 6;
    public static final byte ITEM_USE = -43;
    public static final byte ITEM_PICKUP = -20;
    public static final byte ITEM_DROP = -19;
    public static final byte ITEM_MAP_ADD = 68;
    public static final byte ITEM_MAP_REMOVE = -21;

    // Combat & Skills
    public static final byte SKILL_SELECT = 34;
    public static final byte PLAYER_ATTACK_MOB = -45;
    public static final byte MOB_HP_UPDATE = -9;
    public static final byte MOB_DIE = -12;
    public static final byte MOB_RESPAWN = -13;
    public static final byte PLAYER_EXP_UPDATE = -3;

    // Chat, NPC & Social
    public static final byte NPC_MENU = 32;
    public static final byte NPC_CONFIRM = 33;
    public static final byte CHAT_MAP = 44;
    public static final byte CHAT_WORLD = -71;
    public static final byte CLAN_ACTION = -53;
    public static final byte CLAN_CHAT = -51;
    public static final byte SERVER_DIALOG = -26;
    public static final byte SERVER_MESSAGE = -25;
}
