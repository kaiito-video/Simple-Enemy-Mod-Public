package net.nekoyuni.SimpleEnemyMod.entity.unit.util;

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

        Player pa = resolvePlayer(a);
        Player pb = resolvePlayer(b);
        if (pa == null || pb == null) {
            return false;
        }

        Team ta = pa.getTeam();
        Team tb = pb.getTeam();
        if (ta == null || tb == null) {
            return false;
        }

        return ta == tb || ta.isAlliedTo(tb);
    }

    private static Player resolvePlayer(Entity entity) {
        if (entity instanceof Player player) {
            return player;
        }
        if (entity instanceof PmcUnitEntity pmc) {
            UUID owner = pmc.getOwnerUUID();
            if (owner == null) {
                return null;
            }
            return pmc.level().getPlayerByUUID(owner);
        }
        return null;
    }
}
