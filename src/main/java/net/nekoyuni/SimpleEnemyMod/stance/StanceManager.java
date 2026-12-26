package net.nekoyuni.SimpleEnemyMod.stance;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Team;
import net.nekoyuni.SimpleEnemyMod.config.common.FactionsConfig;
import net.nekoyuni.SimpleEnemyMod.entity.unit.PmcUnitEntity;
import net.nekoyuni.SimpleEnemyMod.entity.unit.util.TeamRelations;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Public API for stance settings. No permission checks here: callers must do their own.
 */
public final class StanceManager {

    private static final Map<String, Long> PROVOKED = new HashMap<>();

    private StanceManager() {
    }

    // A null value removes the setting.
    public static void setPlayerUnaffiliated(MinecraftServer server, UUID player, Stance value) {
        StanceData data = StanceData.get(server);
        put(data, data.playerUnaffiliated, player.toString(), value);
    }

    public static void setTeamUnaffiliated(MinecraftServer server, String team, Stance value) {
        StanceData data = StanceData.get(server);
        put(data, data.teamUnaffiliated, team, value);
    }

    public static void setSolo(MinecraftServer server, UUID player, Stance value) {
        StanceData data = StanceData.get(server);
        put(data, data.playerSolo, player.toString(), value);
    }

    // Effective stance toward players without a team.
    public static Stance getUnaffiliated(MinecraftServer server, UUID player, String team) {
        StanceData data = StanceData.get(server);
        Stance own = data.playerUnaffiliated.get(player.toString());
        if (own != null) {
            return own;
        }
        Stance shared = team == null ? null : data.teamUnaffiliated.get(team);
        return shared != null ? shared : FactionsConfig.DEFAULT_STANCE_UNAFFILIATED.get();
    }

    // Effective stance while the owner has no team.
    public static Stance getSolo(MinecraftServer server, UUID player) {
        Stance own = StanceData.get(server).playerSolo.get(player.toString());
        return own != null ? own : FactionsConfig.DEFAULT_STANCE_SOLO.get();
    }

    private static void put(StanceData data, Map<String, Stance> map, String key, Stance value) {
        if (value == null) {
            map.remove(key);
        } else {
            map.put(key, value);
        }
        data.setDirty();
    }

    public static boolean isNeutralToward(PmcUnitEntity pmc, LivingEntity target) {
        MinecraftServer server = pmc.getServer();
        UUID owner = pmc.getOwnerUUID();
        if (server == null || owner == null
                || !(target instanceof Player || target instanceof PmcUnitEntity)) {
            return false;
        }

        Team ownerTeam = TeamRelations.resolveTeam(pmc);
        Stance stance;
        if (ownerTeam == null) {
            stance = getSolo(server, owner);
        } else if (TeamRelations.resolveTeam(target) == null) {
            stance = getUnaffiliated(server, owner, ownerTeam.getName());
        } else {
            return false;
        }
        return stance == Stance.NEUTRAL && !isProvoked(pmc, target);
    }

    static void provoke(PmcUnitEntity pmc, LivingEntity attacker) {
        long until = pmc.level().getGameTime() + FactionsConfig.RETALIATION_TICKS.get();
        PROVOKED.put(key(pmc, attacker), until);
    }

    private static boolean isProvoked(PmcUnitEntity pmc, LivingEntity attacker) {
        Long until = PROVOKED.get(key(pmc, attacker));
        return until != null && until > pmc.level().getGameTime();
    }

    private static String key(PmcUnitEntity pmc, LivingEntity attacker) {
        UUID side = FactionsConfig.RETALIATION_SHARED.get() ? pmc.getOwnerUUID() : pmc.getUUID();
        return side + ":" + attacker.getUUID();
    }

    static void clearProvoked() {
        PROVOKED.clear();
    }
}
