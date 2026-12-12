package wandcraft.casting.spells;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class RewindTracker {
    private static final int interval = 3;
    private static final int capacity = 8 * 20 / interval;
    private static final int range = 128;

    public record Snapshot(ResourceKey<Level> dimension, Vec3 pos, float yRot, float xRot, float health, int fireTicks){}
    private static final Map<UUID, History> histories = new HashMap<>();

    public static class History {
        final Snapshot[] history =  new Snapshot[capacity];
        int index = 0;
        int count = 0;
        long lastSeen;

        void add(Snapshot snapshot){
            history[index] = snapshot;
            index = (index + 1) % capacity;
            count = Math.min(count + 1, capacity);
        }

        Snapshot get(int steps){
            if (count == 0) return null;
            steps = Math.min(steps, count - 1);
            return history[Math.floorMod(index - steps - 1, capacity)];
        }
    }

    public static void initialize(){
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            long now = server.getTickCount();
            if (now % interval != 0) return;

            Set<LivingEntity> tracked = new HashSet<>();
            for (Player p: server.getPlayerList().getPlayers()){
                tracked.add(p);
                tracked.addAll(p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range)));
            }
            for (LivingEntity e: tracked){
                if (!e.isAlive()) continue;
                History h = histories.computeIfAbsent(e.getUUID(), id -> new History());
                h.add(createSnapshot(e));
                h.lastSeen = now;
            }
            histories.values().removeIf(h -> now - h.lastSeen > 200);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> histories.clear());
    }

    private static Snapshot createSnapshot(LivingEntity e){
        return new Snapshot(e.level().dimension(), e.position(),  e.getYRot(), e.getXRot(), e.getHealth(), e.getRemainingFireTicks());
    }

    public static Snapshot getSnapshot(LivingEntity e, int ticksAgo){
        History h = histories.get(e.getUUID());
        return h == null? null:  h.get(ticksAgo/interval);
    }

    public static boolean rewind(LivingEntity e, int ticksAgo){
        Snapshot s = getSnapshot(e, ticksAgo);
        if (s == null || s.dimension != e.level().dimension()) return false;
        if (e instanceof ServerPlayer player) player.connection.teleport(s.pos.x, s.pos.y, s.pos.z, s.yRot, s.xRot);
        else e.teleportTo(s.pos.x, s.pos.y, s.pos.z);
        e.setDeltaMovement(Vec3.ZERO);
        e.resetFallDistance();
        e.setHealth(s.health);
        e.setRemainingFireTicks(s.fireTicks);
        return true;
    }

}
