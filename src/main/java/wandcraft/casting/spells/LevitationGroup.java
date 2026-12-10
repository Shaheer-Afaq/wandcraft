package wandcraft.casting.spells;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import wandcraft.casting.CastContext;
import wandcraft.casting.data.DomeData;

import java.util.*;

import static wandcraft.casting.CastUtils.forEachEntityInRadius;
import static wandcraft.casting.CastUtils.isPresent;
import static wandcraft.mod_registerers.ModAttachments.DOME;

public class LevitationGroup {
    private static final int COLOR = 0xb5fcff;

    private final CastContext ctx;
    private LivingEntity target;
    private final float bubbleRadius;
    private final Set<LivingEntity> targets = new HashSet<>();
    private final Map<LivingEntity, Integer> outTicks =  new HashMap<>();

    public LevitationGroup(CastContext ctx, LivingEntity target, float bubbleRadius, int duration) {
        this.ctx = ctx;
        this.target = target;
        this.bubbleRadius = bubbleRadius;
        markDome(target, duration, 0.05f, 0.05f);
    }

    public LivingEntity getTarget() {return target;}

    private void markDome(LivingEntity target, int remainingTicks, float fadeIn, float fadeOut) {
        target.setAttached(DOME, new DomeData(bubbleRadius, COLOR, ctx.spell, ctx.level.getGameTime(), remainingTicks, fadeIn, fadeOut));
    }

    public boolean ensureMainTarget(Vec3 center, int remainingTicks){
        targets.removeIf(e -> {
            if (isPresent(e, ctx.level)) return false;
            outTicks.remove(e);
            return true;
        });

        if (isPresent(target, ctx.level)) return true;
        target.setAttached(DOME, null);

        LivingEntity next = targets.stream().min(Comparator.comparingDouble(e -> e.position().distanceToSqr(center))).orElse(null);
        if (next == null) return false;

        targets.remove(next);
        outTicks.remove(next);
        target = next;

        markDome(target, remainingTicks, 0, 0.05f);
        return true;
    }

    public void grab(Vec3 center, float radius){
        forEachEntityInRadius(ctx.level, ctx.caster, center, radius, e ->{
            if (e == target || e.getAttached(DOME) != null) return;
            targets.add(e);
        });
    }

    public void pullAll(Vec3 center, float maxSpeed){
        levitate(target, center, maxSpeed);
        for (LivingEntity e: targets) levitate(e, center, maxSpeed);
    }

    private static void levitate(LivingEntity target, Vec3 to, float maxSpeed){
        Vec3 pull = to.subtract(target.getBoundingBox().getCenter());
        if (pull.length() > maxSpeed) pull = pull.normalize().scale(maxSpeed);
        target.setDeltaMovement(pull);

        if (target instanceof ServerPlayer player) player.connection.send(new ClientboundSetEntityMotionPacket(player));
        target.resetFallDistance();
        target.setNoGravity(true);
    }


    public void releaseStuck(Vec3 to, float pullRadius, int releaseAfter) {
        targets.removeIf(e->{
            if (e.position().distanceTo(to) > pullRadius) {
                if (outTicks.merge(e, 1, Integer::sum) >= releaseAfter) {
                    e.setNoGravity(false);
                    outTicks.remove(e);
                    return true;
                }
            } else {
                outTicks.remove(e);
            }
            return false;
        });
    }

    public void releaseAll(){
        target.setAttached(DOME, null);
        target.setNoGravity(false);
        for (LivingEntity e: targets) e.setNoGravity(false);
        targets.clear();
        Vec3 pos = target.position();
        ctx.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y, pos.z, 20, 0.3, 0.3, 0.3, 0.01);
    }
}
