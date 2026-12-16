package wandcraft.casting.spells;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import wandcraft.casting.CastContext;
import wandcraft.casting.SpellScheduler;

import java.util.*;

public class RewindTracker {
    public static final int interval = 1;
    private static final int capacity = 140 / interval;
    private static final int range = 70;

    public record Snapshot(ResourceKey<Level> dimension, Vec3 pos, float yRot, float xRot, float health, int fireTicks, int foodLevel){}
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

        List<Snapshot> getHistory(int steps){
            List<Snapshot> history = new ArrayList<>();
            for (int i = 0; i <= Math.min(steps, count - 1); i++) history.add(get(i));
            return history;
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

        return new Snapshot(e.level().dimension(), e.position(),  e.getYRot(), e.getXRot(), e.getHealth(), e.getRemainingFireTicks(), e instanceof Player player? player.getFoodData().getFoodLevel(): 0);
    }

    public static List<Snapshot> getHistory(LivingEntity e, int ticksAgo){
        History h =  histories.get(e.getUUID());
        if (h == null) return List.of();
        List<Snapshot> history = new ArrayList<>();

        for (Snapshot s: h.getHistory(ticksAgo/interval)){
            if (s.dimension() != e.level().dimension()) break;
            history.add(s);
        }
        return history;
    }

    public static boolean rewind(LivingEntity e, Snapshot s){
        if (s == null || s.dimension != e.level().dimension()) return false;
        if (e instanceof ServerPlayer player) {
            player.connection.teleport(s.pos.x, s.pos.y, s.pos.z, s.yRot, s.xRot);
            player.getFoodData().setFoodLevel(s.foodLevel);
        }
        else e.teleportTo(s.pos.x, s.pos.y, s.pos.z);
        e.setDeltaMovement(Vec3.ZERO);
        e.resetFallDistance();
        e.setHealth(s.health);
        e.setRemainingFireTicks(s.fireTicks);
        return true;
    }

}
