package net.nekoyuni.SimpleEnemyMod.stance;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.nekoyuni.SimpleEnemyMod.SimpleEnemyMod;
import net.nekoyuni.SimpleEnemyMod.config.common.FactionsConfig;
import net.nekoyuni.SimpleEnemyMod.entity.unit.PmcUnitEntity;

@Mod.EventBusSubscriber(modid = SimpleEnemyMod.MODID)
public class RetaliationEventHandler {

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof PmcUnitEntity pmc)
                || pmc.level().isClientSide
                || !FactionsConfig.TEAM_SYSTEM_ENABLED.get()) {
            return;
        }
        if (event.getSource().getEntity() instanceof LivingEntity attacker
                && attacker != pmc
                && (attacker instanceof Player || attacker instanceof PmcUnitEntity)
                && pmc.getOwnerUUID() != null) {
            StanceManager.provoke(pmc, attacker);
            // setTarget itself still rejects allies.
            if (pmc.getTarget() == null && pmc.isFireAllowed() && pmc.canAttack(attacker)) {
                pmc.setTarget(attacker);
            }
        }
    }

    // Drop targets that became friendly (provocation expired, setting or team changed).
    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof PmcUnitEntity pmc
                && !pmc.level().isClientSide
                && pmc.tickCount % 20 == 0
                && FactionsConfig.TEAM_SYSTEM_ENABLED.get()) {
            pmc.dropFriendlyTarget();
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        StanceManager.clearProvoked();
    }
}
