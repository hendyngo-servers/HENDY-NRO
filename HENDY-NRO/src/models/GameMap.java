package models;

import java.util.ArrayList;
import java.util.List;

/**
 * Container owning all Zone instances for a single MapTemplate.
 */
public class GameMap {
    public final TemplateModels.MapTemplate template;
    public final List<Zone> zones = new ArrayList<>();

    public GameMap(TemplateModels.MapTemplate template, List<TemplateModels.MobTemplate> mobTemplates) {
        this.template = template;
        for (byte z = 0; z < template.zones; z++) {
            Zone zone = new Zone(this, z, template.maxPlayerPerZone);
            int mobId = 0;
            for (TemplateModels.MobSpawn spawn : template.mobSpawns) {
                TemplateModels.MobTemplate mt = mobTemplates.stream()
                        .filter(m -> m.id() == spawn.templateId())
                        .findFirst()
                        .orElse(null);
                String mobName = mt == null ? "Unknown Mob" : mt.name();
                int pctDame = mt == null ? 5 : Math.max(1, mt.percentDame());
                int computedDame = Math.max(1, spawn.maxHp() * pctDame / 100);
                zone.addMob(new Mob(mobId++, spawn.templateId(), mobName, spawn.maxHp(), computedDame, spawn.x(), spawn.y()));
            }
            zones.add(zone);
        }
    }

    public Zone pickAvailableZone() {
        for (Zone z : zones) {
            if (!z.isFull()) return z;
        }
        return zones.isEmpty() ? null : zones.get(0);
    }

    public Zone getZone(byte zoneId) {
        if (zoneId < 0 || zoneId >= zones.size()) return null;
        return zones.get(zoneId);
    }

    public void tick(long nowMs) {
        for (Zone zone : zones) {
            zone.tick(nowMs);
        }
    }
}
