package services;

import models.Player;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Clan coordinator aligned with `clan_sv1` and `clan_sv2` tables in Hendy.sql.
 */
public class ClanService {
    public record Clan(
            int id,
            int serverId,
            String name,
            String slogan,
            int imgId,
            long powerPoint,
            short maxMember,
            int clanPoint,
            int level,
            String doanhTraiJson,
            String banDoKhoBauJson,
            CopyOnWriteArrayList<Integer> memberIds
    ) {}

    private final Map<Integer, Clan> clansSv1 = new ConcurrentHashMap<>();
    private final Map<Integer, Clan> clansSv2 = new ConcurrentHashMap<>();
    private final AtomicInteger nextClanId = new AtomicInteger(100);

    private Map<Integer, Clan> mapForServer(int serverId) {
        return serverId == 2 ? clansSv2 : clansSv1;
    }

    public Clan createClan(int serverId, Player founder, String name, String slogan, int imgId) {
        int id = nextClanId.getAndIncrement();
        CopyOnWriteArrayList<Integer> members = new CopyOnWriteArrayList<>();
        members.add(founder.id);
        Clan clan = new Clan(
                id,
                serverId,
                name.trim(),
                slogan == null ? "" : slogan.trim(),
                imgId,
                0L,
                (short) 10,
                0,
                1,
                "[0,\"0\"]",
                "[0,\"null\"]",
                members
        );
        mapForServer(serverId).put(id, clan);
        founder.setClanIdForServer(serverId, id);
        return clan;
    }

    public boolean joinClan(int serverId, Player player, int clanId) {
        Clan clan = mapForServer(serverId).get(clanId);
        if (clan == null || clan.memberIds().size() >= clan.maxMember()) return false;
        if (!clan.memberIds().contains(player.id)) {
            clan.memberIds().add(player.id);
        }
        player.setClanIdForServer(serverId, clanId);
        return true;
    }

    public Clan getClan(int serverId, int clanId) {
        return mapForServer(serverId).get(clanId);
    }

    public String tableNameForServer(int serverId) {
        return serverId == 2 ? "clan_sv2" : "clan_sv1";
    }
}
