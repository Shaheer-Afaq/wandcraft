package wandcraft.casting.spells;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static wandcraft.casting.CastUtils.*;
import static wandcraft.casting.SpellScheduler.endCast;
import static wandcraft.casting.spells.RewindTracker.*;
import static wandcraft.mod_registerers.ModAttachments.DOME;

public class RewindSpells {
    public static void register(){
        SpellRegistry.register(Spell.REWIND, SpellType.MELEE, RewindSpells::melee);
        SpellRegistry.register(Spell.REWIND, SpellType.RANGE, RewindSpells::range);
        SpellRegistry.register(Spell.REWIND, SpellType.SELF, RewindSpells::self);

        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, _, amount)->{
            DomeData data = entity.getAttached(DOME);
            if (data == null) return true;
            return data.spell() != Spell.REWIND;
        });
    }

    private static boolean melee(CastContext ctx){
        LivingEntity target = getTargetInRange(ctx.caster, 4);
        if (target == null) return false;
        int ticksAgo = ctx.isLong? 160: 70;

        startRewind(ctx, target, null, ticksAgo,
            entities -> {
                if (ctx.isStrong) entities.forEach(e -> {
                    e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 2));
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0));
                });
            }, null);
        return true;
    }

    private static boolean range(CastContext ctx) {
        int holdDuration = ctx.isLong? 140: 70;
        int searchDuration = 80;

        SpellProjectileEntity projectile = new SpellProjectileEntity(ModEntities.INVISIBLE_PROJECTILE, ctx.level);
        AtomicReference<LivingEntity> hit = new AtomicReference<>();

        SpellScheduler.start(ctx, searchDuration, 1, c ->{},
                c->{
                    projectile.discard();
                    LivingEntity target = hit.get();
                    if (target == null || !isPresent(target, c.level)) return;
                    if (!isPresent(c.caster, c.level)) return;
                    Vec3 casterPos = ctx.caster.position();
                    ctx.caster.connection.send(new ClientboundSoundPacket(SoundEvents.NOTE_BLOCK_CHIME, SoundSource.PLAYERS, casterPos.x, casterPos.y, casterPos.z, 2, 1, 1));

                    Vec3 center = target.getBoundingBox().getCenter();

                    List<LivingEntity> entities = new ArrayList<>();
                    entities.add(target);
                    if (ctx.isSplash) forEachEntityInRadius(ctx.level, ctx.caster, center, 2, entities::add);

                    SpellScheduler.start(ctx, holdDuration, 1, c2->{
                        entities.forEach(e->{
                            Vec3 pos = e.position().add(0, e.getBbHeight(), 0);
                            double width = e.getBbWidth() / 4;
                            ctx.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 5, width, 0.2, width, 0);
                        });
                        ctx.level.sendParticles(ParticleTypes.WAX_ON, center.x, center.y, center.z,5, 0.2, 0.2, 0.2, 0);
                        ctx.level.sendParticles(ParticleTypes.END_ROD, center.x, center.y, center.z,5, 0.2, 0.2, 0.2, 0);
                    },
                    c2-> startRewind(c2, target, entities, holdDuration,
                        entitySet ->{
                            if (ctx.isStrong) entitySet.forEach(e -> {
                                e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 2));
                                e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0));
                            });
                        }, null));
                });

        projectile.init(ctx, Spell.REWIND, true,
                orb -> {
                    if (!isPresent(ctx.caster, ctx.level)) {
                        orb.discard();
                        endCast(ctx);
                        return;
                    }
                    Vec3 orbPos = orb.getBoundingBox().getCenter();
                    Vec3 pos = ctx.caster.getBoundingBox().getCenter();
                    if (ctx.age % 4 == 0) {
                        ctx.level.playSound(null, orb.getX(), orb.getY(), orb.getZ(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1, ctx.progress() * 0.8f + 0.8f);
                        ctx.level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1, ctx.progress() * 0.8f + 0.8f);
                    }

                    ctx.level.sendParticles(ParticleTypes.WAX_ON, true, false, orbPos.x, orbPos.y, orbPos.z, 20, 0.3, 0.3, 0.3, 0.03);
                    double angle = ctx.age * 0.3;

                    for (int i = 0; i < 3; i++){
                        Vec3 pos2 = orbPos.add(orb.getDeltaMovement().normalize().scale(0.5));
                        Vec3 dir = directionAroundPerpendicular(orb.getDeltaMovement(), angle + i * Math.PI * 2/3);
                        ctx.level.sendParticles(ParticleTypes.END_ROD, true, false, orbPos.x, orbPos.y, orbPos.z, 0, dir.x, dir.y, dir.z, 0.06);
                        ctx.level.sendParticles(ParticleTypes.END_ROD, true, false, pos2.x, pos2.y, pos2.z, 0, dir.x, dir.y, dir.z, 0.06);
                    }

                    LivingEntity entity = getNearestEntity(ctx.level, ctx.caster, orbPos, 1.5f);
                    if (entity != null) {
                        hit.set(entity);
                        endCast(ctx);
                        orb.discard();
                    }
                },
                (_, _) -> endCast(ctx));

        Vec3 dir = ctx.caster.getHeadLookAngle();
        projectile.setPos(ctx.caster.getBoundingBox().getCenter().add(dir));
        projectile.shoot(dir.x, dir.y, dir.z, 1.5f, 0);
        ctx.level.addFreshEntity(projectile);

        return true;
    }
    private static boolean self(CastContext ctx) {
        int ticksAgo = ctx.isLong? 140: 70;

        startRewind(ctx, ctx.caster, null, ticksAgo, null,
            _ ->{
            if (ctx.isStrong){
                List<MobEffectInstance> effects = List.copyOf(ctx.caster.getActiveEffects());
                effects.forEach(effect -> {
                    if (effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) ctx.caster.removeEffect(effect.getEffect());
                });
                Vec3 c = ctx.caster.getBoundingBox().getCenter();
                forEachEntityInRadius(ctx.level, ctx.caster, c, 3, e-> {
                    e.push(e.getBoundingBox().getCenter().subtract(c).normalize().scale(2));
                    if (e instanceof ServerPlayer p) p.connection.send(new ClientboundSetEntityMotionPacket(p));
                });
                ctx.level.playSound(null, c.x, c.y, c.z, SoundEvents.GHAST_SHOOT, SoundSource.PLAYERS, 1, 2);
                sendParticleBurst(ctx.level, c, 100, 0.3, List.of(ParticleTypes.WHITE_SMOKE, ParticleTypes.CLOUD));
            }
        });
        return true;
    }

    private static void startRewind(CastContext ctx, LivingEntity main, List<LivingEntity> entities, int ticksAgo, Consumer<Set<LivingEntity>> onStart, Consumer<Set<LivingEntity>> onEnd) {
        Vec3 center = main.getBoundingBox().getCenter();
        Map<LivingEntity, List<Snapshot>> histories = new HashMap<>();

        if (ctx.isSplash) {
            if (entities == null) forEachEntityInRadius(ctx.level, ctx.caster, center, 4, e -> {
                if (isRewinding(e)) return;
                histories.put(e, getHistory(e, ticksAgo));
            });
            else entities.forEach(e -> histories.put(e, getHistory(e, ticksAgo)));
        }
        if (!isRewinding(main)) histories.put(main, getHistory(main, ticksAgo));

        if (onStart != null) onStart.accept(histories.keySet());
        histories.keySet().forEach(e -> e.setAttached(DOME, new DomeData((e.getBbHeight() > e.getBbWidth()? e.getBbHeight()/2 : e.getBbWidth()/2) + 0.2f,
                0xb7b7b7, Spell.REWIND, ctx.level.getGameTime(), ticksAgo/4, 0.1f, 0.1f)));

        SpellScheduler.start(ctx, ticksAgo/4, 1,
            c ->{
                histories.forEach((e, s) -> {
                    if (!isPresent(e, c.level) || s.isEmpty()) return;
                    rewind(e, s.get((int) (c.progress() * (s.size() - 1))));
                });
                ctx.level.playSound(null, ctx.caster.blockPosition(), SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 1f, c.progress() * 0.5f + 0.5f);
                ctx.level.playSound(null, ctx.caster.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1f, c.progress() * 0.5f + 0.5f);
            },
            c->{
                histories.keySet().forEach(e -> e.removeAttached(DOME));
                if (onEnd != null) onEnd.accept(histories.keySet());
        });
    }

    private static boolean isRewinding(LivingEntity entity){
        DomeData data = entity.getAttached(DOME);
        if (data == null) return false;
        return data.spell() == Spell.REWIND;
    }
}
