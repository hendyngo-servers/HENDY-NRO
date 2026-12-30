package server;

import consts.ConstGame;
import database.DatabaseManager;
import models.GameMap;
import models.TemplateModels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Loads core world maps, mob templates, and starter NPC definitions from `hendy` or fallback defaults.
 */
public class GameDataManager {
    public final List<TemplateModels.MobTemplate> mobTemplates = new ArrayList<>();
    public final List<TemplateModels.NpcTemplate> npcTemplates = new ArrayList<>();
    public final List<TemplateModels.CaptionTemplate> captions = new ArrayList<>();
    public final List<TemplateModels.AchievementTemplate> achievements = new ArrayList<>();
    public final Map<Short, GameMap> maps = new ConcurrentHashMap<>();

    public void loadFromDatabaseOrDefaults(DatabaseManager db, boolean dbReady) {
        if (dbReady) {
            mobTemplates.clear();
            mobTemplates.addAll(db.loadMobTemplates());
            npcTemplates.clear();
            npcTemplates.addAll(db.loadNpcTemplates());
            captions.clear();
            captions.addAll(db.loadCaptions());
            achievements.clear();
            achievements.addAll(db.loadAchievements());
        }
        if (mobTemplates.isEmpty() || npcTemplates.isEmpty()) {
            loadDefaultTemplates();
        } else if (maps.isEmpty()) {
            loadDefaultStarterMaps();
        }
    }

    public void loadDefaultTemplates() {
        mobTemplates.clear();
        mobTemplates.add(new TemplateModels.MobTemplate((short) 0, (byte) 0, "Mộc nhân", 1, (short) 0, (short) 1, (short) 25, (short) 5, (short) 20));
        mobTemplates.add(new TemplateModels.MobTemplate((short) 1, (byte) 1, "Khủng long", 100, (short) 60, (short) 1, (short) 25, (short) 5, (short) 20));
        mobTemplates.add(new TemplateModels.MobTemplate((short) 2, (byte) 1, "Lợn lòi", 200, (short) 80, (short) 2, (short) 25, (short) 8, (short) 22));

        npcTemplates.clear();
        npcTemplates.add(new TemplateModels.NpcTemplate(ConstGame.NPC_ONG_GOHAN, "Ông Gôhan", 18, 19, 20, 349));
        npcTemplates.add(new TemplateModels.NpcTemplate(ConstGame.NPC_ONG_PARAGUS, "Ông Paragus", 24, 25, 26, 348));
        npcTemplates.add(new TemplateModels.NpcTemplate(ConstGame.NPC_ONG_MOORI, "Ông Moori", 21, 22, 23, 347));
        npcTemplates.add(new TemplateModels.NpcTemplate(ConstGame.NPC_BULMA, "Bulma", 42, 43, 44, 562));
        npcTemplates.add(new TemplateModels.NpcTemplate(ConstGame.NPC_DENDE, "Dende", 45, 46, 47, 350));
        npcTemplates.add(new TemplateModels.NpcTemplate(ConstGame.NPC_APPULE, "Appule", 3, 4, 5, 565));

        loadDefaultStarterMaps();
    }

    private void loadDefaultStarterMaps() {
        TemplateModels.MapTemplate langAru = new TemplateModels.MapTemplate(
                (short) 0, "Làng Aru", (byte) 14, (byte) 15, "[0,0,0,1,0]",
                (byte) 0, ConstGame.PLANET_EARTH, (byte) 0, (short) 1, (short) 0
        );
        langAru.waypoints.add(new TemplateModels.Waypoint("Đồi hoa cúc", (short) 1224, (short) 408, (short) 1248, (short) 432, false, false, (short) 1, (short) 60, (short) 384));
        langAru.waypoints.add(new TemplateModels.Waypoint("Nhà Gôhan", (short) 288, (short) 408, (short) 360, (short) 432, true, true, (short) 21, (short) 489, (short) 336));
        langAru.mobSpawns.add(new TemplateModels.MobSpawn((short) 0, (byte) 1, 100, (short) 780, (short) 432));
        langAru.mobSpawns.add(new TemplateModels.MobSpawn((short) 0, (byte) 1, 100, (short) 900, (short) 432));
        langAru.npcSpawns.add(new TemplateModels.NpcSpawn(ConstGame.NPC_BULMA, (short) 192, (short) 432));

        TemplateModels.MapTemplate doiHoaCuc = new TemplateModels.MapTemplate(
                (short) 1, "Đồi hoa cúc", (byte) 12, (byte) 15, "[0,0,0,1,0]",
                (byte) 0, ConstGame.PLANET_EARTH, (byte) 0, (short) 1, (short) 0
        );
        doiHoaCuc.waypoints.add(new TemplateModels.Waypoint("Làng Aru", (short) 0, (short) 384, (short) 24, (short) 432, false, false, (short) 0, (short) 1200, (short) 408));
        doiHoaCuc.mobSpawns.add(new TemplateModels.MobSpawn((short) 1, (byte) 2, 100, (short) 360, (short) 360));
        doiHoaCuc.mobSpawns.add(new TemplateModels.MobSpawn((short) 2, (byte) 3, 200, (short) 620, (short) 360));

        maps.clear();
        maps.put(langAru.id, new GameMap(langAru, mobTemplates));
        maps.put(doiHoaCuc.id, new GameMap(doiHoaCuc, mobTemplates));
    }
}
