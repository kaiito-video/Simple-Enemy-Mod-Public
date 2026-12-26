package net.nekoyuni.SimpleEnemyMod.entity.unit.util;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Team;
import net.nekoyuni.SimpleEnemyMod.config.common.FactionsConfig;
import net.nekoyuni.SimpleEnemyMod.entity.unit.PmcUnitEntity;

import java.util.UUID;

public final class TeamRelations {

    private TeamRelations() {
    }

    public static boolean isSameTeam(Entity a, Entity b) {
        if (!FactionsConfig.TEAM_SYSTEM_ENABLED.get()) {
            return false;
        }
        if (a == null || b == null || a.level().isClientSide) {
            return false;
        }

        UUID ownerA = ownerOf(a);
        if (ownerA != null && ownerA.equals(ownerOf(b))) {
            return true;
        }

        Team ta = resolveTeam(a);
        Team tb = resolveTeam(b);
        if (ta == null || tb == null) {
            return false;
        }

        return ta == tb || ta.isAlliedTo(tb);
    }

    private static UUID ownerOf(Entity entity) {
        if (entity instanceof Player player) {
            return player.getUUID();
        }
        return entity instanceof PmcUnitEntity pmc ? pmc.getOwnerUUID() : null;
    }

    public static Team resolveTeam(Entity entity) {
        if (entity instanceof Player player) {
            return player.getTeam();
        }
        if (entity instanceof PmcUnitEntity pmc) {
            UUID owner = pmc.getOwnerUUID();
            if (owner == null) {
                return null;
            }
            MinecraftServer server = pmc.getServer();
            if (server == null) {
                return null;
            }
            ServerPlayer online = server.getPlayerList().getPlayer(owner);
            if (online != null) {
                pmc.setOwnerName(online.getScoreboardName());
                return online.getTeam();
            }
            String name = pmc.getOwnerName();
            if (name == null) {
                return null;
            }
            return server.getScoreboard().getPlayersTeam(name);
        }
        return null;
    }
}
