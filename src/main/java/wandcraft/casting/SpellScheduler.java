package wandcraft.casting;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class SpellScheduler {
    private static final List<ActiveCast> ACTIVE_CASTS = new ArrayList<>();

    record ActiveCast(CastContext ctx, int ticks, int interval, BiConsumer<CastContext, Integer> onTick, Consumer<CastContext> onEnd) {}

    public static void start(CastContext ctx, int ticks, int interval, BiConsumer<CastContext, Integer> onTick, Consumer<CastContext> onEnd){
        ctx.totalTicks = ticks;
        ACTIVE_CASTS.add(new ActiveCast(ctx, ticks, interval, onTick, onEnd));
    }

    public static void initialize(){
        ServerTickEvents.END_SERVER_TICK.register(server -> tick());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ACTIVE_CASTS.clear());
    }

    public static void tick(){
        for (ActiveCast activeCast : List.copyOf(ACTIVE_CASTS)){
            CastContext ctx = activeCast.ctx;
            if (ctx.age% activeCast.interval()==0) activeCast.onTick.accept(ctx, ctx.age);
            ctx.age++;

            if (ctx.age >= ctx.totalTicks) {
                ACTIVE_CASTS.remove(activeCast);
                activeCast.onEnd.accept(ctx);
            }
        }
    }
}
