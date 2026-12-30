package models;

import java.util.ArrayList;
import java.util.List;

/**
 * Immutable template DTOs aligned with the 51-table `hendy` schema (Hendy.sql).
 */
public final class TemplateModels {
    private TemplateModels() {}

    // `map_template.waypoints`: ["name", minX, minY, maxX, maxY, isEnter, isOffline, goMap, goX, goY]
    public record Waypoint(
            String name,
            short minX,
            short minY,
            short maxX,
            short maxY,
            boolean isEnter,
            boolean isOffline,
            short goMap,
            short goX,
            short goY
    ) {}

    // `map_template.mobs`: [templateId, level, maxHp, x, y]
    public record MobSpawn(short templateId, byte level, int maxHp, short x, short y) {}

    // `map_template.npcs`: [npcTemplateId, x, y]
    public record NpcSpawn(short templateId, short x, short y) {}

    public static final class MapTemplate {
        public final short id;
        public final String name;
        public final byte zones;
        public final byte maxPlayerPerZone;
        public final String dataJson;
        public final byte type;
        public final byte planetId;
        public final byte bgType;
        public final short tileId;
        public final short bgId;
        public final List<Waypoint> waypoints = new ArrayList<>();
        public final List<MobSpawn> mobSpawns = new ArrayList<>();
        public final List<NpcSpawn> npcSpawns = new ArrayList<>();

        public MapTemplate(short id, String name, byte zones, byte maxPlayerPerZone, String dataJson,
                           byte type, byte planetId, byte bgType, short tileId, short bgId) {
            this.id = id;
            this.name = name;
            this.zones = zones;
            this.maxPlayerPerZone = maxPlayerPerZone;
            this.dataJson = dataJson;
            this.type = type;
            this.planetId = planetId;
            this.bgType = bgType;
            this.tileId = tileId;
            this.bgId = bgId;
        }
    }

    // `mob_template` (9 cols)
    public record MobTemplate(
            short id,
            byte type,
            String name,
            int hp,
            short rangeMove,
            short speed,
            short dartType,
            short percentDame,
            short percentPotential
    ) {}

    // `npc_template` (6 cols)
    public record NpcTemplate(short id, String name, int head, int body, int leg, int avatar) {}

    // `item_template` (14 cols)
    public record ItemTemplate(
            short id,
            int type,
            short gender,
            String name,
            String description,
            int iconId,
            int part,
            boolean stackable,
            int powerRequire,
            int gold,
            int gem,
            int head,
            int body,
            int leg
    ) {}

    // `item_option_template` (2 cols) & `type_item` (2 cols)
    public record ItemOptionTemplate(int id, String name) {}
    public record ItemTypeTemplate(int id, String name) {}

    // `skill_template` (10 cols)
    public record SkillTemplate(
            int nclassId,
            int id,
            String name,
            short maxPoint,
            short manaUseType,
            short type,
            int iconId,
            String damInfo,
            int slot,
            String skillsJson
    ) {}

    // `task_main_template` (3 cols) & `task_sub_template` (6 cols)
    public record TaskSubTemplate(int taskMainId, String name, int maxCount, String notify, int npcId, int mapId) {}
    public record TaskMainTemplate(int id, String name, String detail, List<TaskSubTemplate> subTasks) {}

    // `side_task_template` (7 cols)
    public record SideTaskTemplate(int id, String name, String lv1, String lv2, String lv3, String lv4, String lv5) {}

    // `shop`, `tab_shop`, `item_shop`, `item_shop_option`
    public record ShopTemplate(int id, int npcId, String tagName, int typeShop) {}
    public record TabShopTemplate(int id, int shopId, String name) {}
    public record ItemShopTemplate(int id, int tabId, int tempId, boolean isNew, boolean isSell, int typeSell, int cost, int iconSpec) {}

    // `achievement`, `caption`, `intrinsic`, `radar`, `flag_bag`, `dhvt_template`
    public record AchievementTemplate(int id, String info1, String info2, int countPurpose, int gem) {}
    public record CaptionTemplate(int id, String name) {}
    public record IntrinsicTemplate(int id, String name, int p1From, int p1To, int p2From, int p2To, int icon, short gender) {}
    public record RadarTemplate(int id, int iconId, byte rank, int max, int type, int template, String name, String info, String optionsJson, int require, int requireLevel, short auraId) {}
    public record FlagBagTemplate(int id, String iconData, String name, int gold, int gem, int iconId) {}
    public record DhvtTemplate(int id, String cup, String time, int gem, int gold, int minStart, int minLimit) {}
}
