package wandcraft.wand;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

public class CastContext {
    public final ServerLevel level;
    public final ServerPlayer caster;
    public float power = 1f;
    public float duration = 1f;
    public boolean splash = false;
    public int repeats = 1;

    public CastContext(ServerPlayer caster) {
        this.level = caster.level();
        this.caster = caster;
    }

    public record Target(Vec3 pos, LivingEntity target) {}

    @FunctionalInterface public interface SpellEffect {void apply(CastContext ctx, Target target);}
    @FunctionalInterface public interface SpellDelivery {void deliver(CastContext ctx, Consumer<Target> onHit);}
    @FunctionalInterface public interface SpellModifier {void modify(CastContext ctx);}
}
