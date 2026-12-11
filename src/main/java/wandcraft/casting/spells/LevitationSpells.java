package wandcraft.casting.spells;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import wandcraft.casting.CastContext;
import wandcraft.casting.SpellRegistry;
import wandcraft.casting.SpellScheduler;
import wandcraft.casting.data.DomeData;
import wandcraft.casting.entities.SpellProjectileEntity;
import wandcraft.mod_registerers.ModEntities;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellType;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static wandcraft.casting.CastUtils.*;
import static wandcraft.casting.SpellScheduler.endCast;
import static wandcraft.mod_registerers.ModAttachments.DOME;

public class LevitationSpells {

    public static void register(){
        SpellRegistry.register(Spell.LEVITATION, SpellType.MELEE, LevitationSpells::melee);
        SpellRegistry.register(Spell.LEVITATION, SpellType.RANGE, LevitationSpells::range);
        SpellRegistry.register(Spell.LEVITATION, SpellType.SELF, LevitationSpells::self);
    }

    private static boolean melee(CastContext ctx){
        LivingEntity target = getTargetInRange(ctx.caster, 4);
        if (target == null || target.getAttached(DOME) != null) return false;

        int duration = ctx.isLong? 240: 180;
        float bubbleRadius = 1.5f;
        int releaseAfter = 15;
        LevitationGroup group = new LevitationGroup(ctx, target, bubbleRadius, releaseAfter);

        SpellScheduler.start(ctx, duration, 1,
            c->{
                Vec3 from = c.caster.getBoundingBox().getCenter();
                Vec3 to = from.add(c.caster.getHeadLookAngle().scale(c.isStrong? 8: 4));

                if (!group.ensureMainTarget(to, c.ticksLeft())) {endCast(c); return;}
                if (c.caster.position().distanceTo(group.getTarget().position()) > 12) {endCast(c); return;}

                if (c.isSplash) group.grab(to, bubbleRadius);
                group.pullAll(to, 3);
                if (c.isSplash) group.releaseStuck(to, bubbleRadius, releaseAfter);

                sendParticleRay(c.level, from, target.getBoundingBox().getCenter(), 0.2f, 2, ParticleTypes.ELECTRIC_SPARK);
                if (ctx.age % 4 == 0) c.level.playSound(null, from.x, from.y, from.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1, c.progress() * 0.8f + 0.8f);
            },
                _ -> group.releaseAll()
        );
        return true;
    }

    private static boolean range(CastContext ctx){
        int searchDuration = ctx.isStrong? 60: 30;
        int holdDuration = ctx.isLong? 130: 70;
        float bubbleRadius = 1f;
        float searchRadius = 2f;

        AtomicReference<LivingEntity> hit = new AtomicReference<>();
        SpellProjectileEntity glowOrb = new SpellProjectileEntity(ModEntities.INVISIBLE_PROJECTILE, ctx.level);
        glowOrb.setAttached(DOME, new DomeData(bubbleRadius, 0xb5fcff, Spell.LEVITATION, ctx.level.getGameTime(), searchDuration, 0.1f, 0.1f));

        SpellScheduler.start(ctx, searchDuration, 1, _ ->{},
                c->{
                    glowOrb.discard();
                    LivingEntity target = hit.get();
                    if (target == null || !isPresent(target, c.level)) return;
                    c.age = 0;

                    LevitationGroup group = new LevitationGroup(c, target, bubbleRadius, holdDuration);
                    AtomicBoolean locked = new AtomicBoolean(false);
                    AtomicReference<Vec3> bubblePos = new AtomicReference<>();

                    if (!isPresent(c.caster, c.level)) return;

                    SpellScheduler.start(c, holdDuration, 1,
                    c2 -> {
                        Vec3 to = c2.caster.getEyePosition().add(c2.caster.getHeadLookAngle().scale(3));
                        Vec3 targetPos = target.getBoundingBox().getCenter();

                        bubblePos.set(targetPos);
                        if (!group.ensureMainTarget(bubblePos.get(), c.ticksLeft())) {endCast(c); return;}

                        if (c2.isSplash && !locked.get()){
                            Vec3 bp = bubblePos.get();
                            if (bp.distanceTo(to) < 1) {
                                locked.set(true);
                            }
                            group.grab(bp, searchRadius);
                            group.pullAll(to, 1);
                            if (ctx.age % 4 == 0) ctx.level.playSound(null, bp.x, bp.y, bp.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1, ctx.progress() * 0.8f + 0.8f);
                        } else {
                            group.pullAll(to, 5);
                        }
                        Vec3 pos = ctx.caster.position();
                        ctx.level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1,  ctx.progress() * 0.8f + 0.8f);
                        sendParticleRay(ctx.level, targetPos, ctx.caster.getBoundingBox().getCenter(), 0.3f, 2, ParticleTypes.ELECTRIC_SPARK);
                    },
                            _ -> group.releaseAll());
                });

        glowOrb.init(ctx, Spell.LEVITATION, true,
            orb -> {
                if (!isPresent(ctx.caster, ctx.level)) {
                    orb.discard();
                    endCast(ctx);
                    return;
                }
                Vec3 center = orb.getBoundingBox().getCenter();

                Vec3 pos = ctx.caster.getBoundingBox().getCenter();
                if (ctx.age % 4 == 0) {
                    ctx.level.playSound(null, orb.getX(), orb.getY(), orb.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1, ctx.progress() * 0.8f + 0.8f);
                    ctx.level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1, ctx.progress() * 0.8f + 0.8f);
                }
                sendParticleRay(ctx.level, center, pos, 0.5f, 2, ParticleTypes.ELECTRIC_SPARK);

                LivingEntity entity = getNearestEntity(ctx.level, ctx.caster, center, bubbleRadius);
                if (entity != null && entity.getAttached(DOME) == null) {
                    hit.set(entity);
                    endCast(ctx);
                    orb.discard();
                }
            },
            (_, _) -> endCast(ctx));
        Vec3 dir = ctx.caster.getHeadLookAngle();
        glowOrb.setPos(ctx.caster.getBoundingBox().getCenter().add(dir));
        glowOrb.shoot(dir.x, dir.y, dir.z, 2, 0);
        ctx.level.addFreshEntity(glowOrb);
        return true;
    }
    private static boolean self(CastContext ctx){
        if (ctx.caster.getAttached(DOME) != null) return false;

        int duration = ctx.isLong? 160: 80;
        float speed = ctx.isStrong? 0.8f: 0.4f;
        float radius = ctx.isSplash? 3: 1;

        ctx.caster.setAttached(DOME, new DomeData(radius, 0xb5fcff, Spell.LEVITATION, ctx.level.getGameTime(), duration, 0.1f, 0.1f));
        Vec3 pos = ctx.caster.getBoundingBox().getCenter();

        Map<LivingEntity, Vec3> entities = new HashMap<>();
        if (ctx.isSplash){
            forEachEntityInRadius(ctx.level, ctx.caster, pos, radius, e -> {
                Vec3 offset = e.getBoundingBox().getCenter().subtract(pos);
                entities.put(e, offset);
            });
        }

        SpellScheduler.start(ctx, duration, 1,
            c -> {
                Vec3 fly = c.caster.getHeadLookAngle().scale(speed);
                c.caster.setDeltaMovement(fly);
                c.caster.resetFallDistance();
                c.caster.connection.send(new ClientboundSetEntityMotionPacket(c.caster));

                Vec3 center = c.caster.getBoundingBox().getCenter();
                if (c.age % 4 == 0) c.level.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1, c.progress() * 0.8f + 0.8f);

                if (c.isSplash) {
                    entities.entrySet().removeIf((e)->{
                        if (!isPresent(e.getKey(), ctx.level)) return true;
                        if (e.getKey().position().distanceTo(center) > 12) return true;
                        levitate(e.getKey(), center.add(e.getValue()), 100);
                        return false;
                    });
                }
            },
            c -> ctx.caster.setAttached(DOME, null)
        );

        return true;
    }

    public static void levitate(LivingEntity target, Vec3 to, float maxSpeed){
        Vec3 pull = to.subtract(target.getBoundingBox().getCenter());
        if (pull.length() > maxSpeed) pull = pull.normalize().scale(maxSpeed);
        target.setDeltaMovement(pull);

        if (target instanceof ServerPlayer player) player.connection.send(new ClientboundSetEntityMotionPacket(player));
        target.resetFallDistance();
    }


}
