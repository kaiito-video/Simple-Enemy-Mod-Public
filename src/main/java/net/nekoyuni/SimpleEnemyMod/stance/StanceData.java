package net.nekoyuni.SimpleEnemyMod.stance;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

class StanceData extends SavedData {

    final Map<String, Stance> playerUnaffiliated = new HashMap<>();
    final Map<String, Stance> teamUnaffiliated = new HashMap<>();
    final Map<String, Stance> playerSolo = new HashMap<>();

    static StanceData get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(StanceData::load, StanceData::new, "sem_stances");
    }

    private static StanceData load(CompoundTag tag) {
        StanceData data = new StanceData();
        read(tag.getCompound("PlayerUnaffiliated"), data.playerUnaffiliated);
        read(tag.getCompound("TeamUnaffiliated"), data.teamUnaffiliated);
        read(tag.getCompound("PlayerSolo"), data.playerSolo);
        return data;
    }

    private static void read(CompoundTag tag, Map<String, Stance> map) {
        for (String key : tag.getAllKeys()) {
            map.put(key, "NEUTRAL".equals(tag.getString(key)) ? Stance.NEUTRAL : Stance.HOSTILE);
        }
    }

    private static CompoundTag write(Map<String, Stance> map) {
        CompoundTag tag = new CompoundTag();
        map.forEach((key, value) -> tag.putString(key, value.name()));
        return tag;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("PlayerUnaffiliated", write(playerUnaffiliated));
        tag.put("TeamUnaffiliated", write(teamUnaffiliated));
        tag.put("PlayerSolo", write(playerSolo));
        return tag;
    }
}
