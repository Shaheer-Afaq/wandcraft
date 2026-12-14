package wandcraft.casting;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static wandcraft.casting.CastUtils.isPresent;

public class SpellScheduler {
    private static final List<ActiveCast> ACTIVE_CASTS = new ArrayList<>();


    record ActiveCast(CastContext ctx, int ticks, int interval, Consumer<CastContext> onTick, Consumer<CastContext> onEnd) {}

    public static void start(CastContext ctx, int ticks, int interval, Consumer<CastContext> onTick, Consumer<CastContext> onEnd){
        ctx.totalTicks = ticks;
        ctx.age = 0;
        ACTIVE_CASTS.add(new ActiveCast(ctx, ticks, interval, onTick, onEnd));
    }

    public static void initialize(){
        ServerTickEvents.END_SERVER_TICK.register(server -> tick());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ACTIVE_CASTS.clear());
    }

    public static void tick(){
        for (ActiveCast activeCast : List.copyOf(ACTIVE_CASTS)){
            CastContext ctx = activeCast.ctx;

            if (!isPresent(ctx.caster, ctx.level)) {
                ACTIVE_CASTS.remove(activeCast);
                activeCast.onEnd.accept(ctx);
                continue;
            }

            if (ctx.age% activeCast.interval()==0) activeCast.onTick.accept(ctx);
            ctx.age++;

            if (ctx.age >= ctx.totalTicks) {
                ACTIVE_CASTS.remove(activeCast);
                activeCast.onEnd.accept(ctx);
            }
        }
    }

    public static List<CastContext> getContexts(ServerPlayer caster){
        List<CastContext> contexts = new ArrayList<>();
        for (ActiveCast activeCast : ACTIVE_CASTS) {
            if (activeCast.ctx().caster == caster) contexts.add(activeCast.ctx);
        }
        return contexts;
    }

    public static void endCast(CastContext ctx){
        ctx.age = ctx.totalTicks;
    }
}
