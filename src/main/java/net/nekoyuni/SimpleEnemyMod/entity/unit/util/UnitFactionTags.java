package net.nekoyuni.SimpleEnemyMod.entity.unit.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.nekoyuni.SimpleEnemyMod.SimpleEnemyMod;
import net.nekoyuni.SimpleEnemyMod.config.common.FactionsConfig;
import net.nekoyuni.SimpleEnemyMod.entity.unit.PmcUnitEntity;
import net.nekoyuni.SimpleEnemyMod.stance.StanceManager;

public final class UnitFactionTags {

    public static final TagKey<EntityType<?>> PMC_UNITS = create("pmc_units");
    public static final TagKey<EntityType<?>> RU_UNITS = create("ru_units");
    public static final TagKey<EntityType<?>> US_UNITS = create("us_units");

    private UnitFactionTags() {
    }

    private static TagKey<EntityType<?>> create(String name) {
        return TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation(SimpleEnemyMod.MODID, name));
    }

    public static boolean isPmcUnit(Entity entity) {
        return isIn(entity, PMC_UNITS);
    }

    public static boolean isRuUnit(Entity entity) {
        return isIn(entity, RU_UNITS);
    }

    public static boolean isUsUnit(Entity entity) {
        return isIn(entity, US_UNITS);
    }

    public static boolean isTaggedUnit(Entity entity) {
        return isPmcUnit(entity) || isRuUnit(entity) || isUsUnit(entity);
    }

    public static boolean isFriendlyToNpcFaction(LivingEntity npc, LivingEntity other) {
        if (npc == null || other == null || npc == other) {
            return false;
        }

        if (isUsUnit(npc)) {
            return isFriendlyToUs(other);
        }
        if (isRuUnit(npc)) {
            return isFriendlyToRu(other);
        }
        if (isPmcUnit(npc)) {
            return isFriendlyToPmc(npc, other);
        }

        return false;
    }

    public static boolean isSameTaggedFaction(Entity first, Entity second) {
        if (first == null || second == null) {
            return false;
        }

        if (FactionsConfig.TEAM_SYSTEM_ENABLED.get() && isPmcUnit(first) && isPmcUnit(second)
                && !isUnownedPmc(first) && !isUnownedPmc(second)) {
            return TeamRelations.isSameTeam(first, second);
        }

        return (isPmcUnit(first) && isPmcUnit(second))
                || (isRuUnit(first) && isRuUnit(second))
                || (isUsUnit(first) && isUsUnit(second));
    }

    public static boolean isFriendlyFire(Entity victim, Entity attacker) {
        if (victim == null || attacker == null || victim == attacker) {
            return false;
        }

        if (FactionsConfig.TEAM_SYSTEM_ENABLED.get()
                && (victim instanceof Player || isPmcUnit(victim))
                && (attacker instanceof Player || isPmcUnit(attacker))
                && !isUnownedPmc(victim) && !isUnownedPmc(attacker)) {
            return FactionsConfig.FRIENDLY_FIRE_BLOCKED.get()
                    && TeamRelations.isSameTeam(victim, attacker);
        }

        if (isSameTaggedFaction(victim, attacker)) {
            return true;
        }

        return victim instanceof Player && isPmcUnit(attacker);
    }

    public static boolean isFriendlyToPmc(LivingEntity target) {
        return target instanceof Player || isPmcUnit(target)
                || (FactionsConfig.RU_UNITS_FRIENDLY.get() && isRuUnit(target))
                || (FactionsConfig.US_UNITS_FRIENDLY.get() && isUsUnit(target));
    }

    public static boolean isFriendlyToPmc(LivingEntity pmc, LivingEntity target) {
        if (FactionsConfig.TEAM_SYSTEM_ENABLED.get()
                && pmc != null && target != null
                && (target instanceof Player || isPmcUnit(target))
                && !isUnownedPmc(target)) {
            if (pmc == target) {
                return true;
            }
            if (pmc instanceof PmcUnitEntity unit && unit.getOwnerUUID() == null) {
                return isFriendlyToPmc(target);
            }
            return TeamRelations.isSameTeam(pmc, target)
                    || (pmc instanceof PmcUnitEntity neutral && StanceManager.isNeutralToward(neutral, target));
        }
        return isFriendlyToPmc(target);
    }

    public static boolean isFriendlyToRu(LivingEntity target) {
        return isRuUnit(target)
                || (FactionsConfig.RU_UNITS_FRIENDLY.get() && isPmcUnit(target))
                || (FactionsConfig.RU_UNITS_FRIENDLY.get() && target instanceof Player);
    }

    public static boolean isFriendlyToUs(LivingEntity target) {
        return isUsUnit(target)
                || (FactionsConfig.US_UNITS_FRIENDLY.get() && isPmcUnit(target))
                || (FactionsConfig.US_UNITS_FRIENDLY.get() && target instanceof Player);
    }

    private static boolean isUnownedPmc(Entity entity) {
        return entity instanceof PmcUnitEntity unit && unit.getOwnerUUID() == null;
    }

    private static boolean isIn(Entity entity, TagKey<EntityType<?>> tag) {
        return entity != null && entity.getType().is(tag);
    }
}
