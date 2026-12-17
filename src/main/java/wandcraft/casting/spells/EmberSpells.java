package wandcraft.casting.spells;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import wandcraft.casting.CastContext;
import wandcraft.casting.SpellRegistry;
import wandcraft.casting.SpellScheduler;
import wandcraft.casting.data.DomeData;
import wandcraft.casting.entities.SpellProjectileEntity;
import wandcraft.mod_registerers.ModAttachments;
import wandcraft.mod_registerers.ModEntities;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static wandcraft.casting.CastUtils.*;
import static wandcraft.mod_registerers.ModAttachments.DOME;

public class EmberSpells {

    public static void register(){
        SpellRegistry.register(Spell.EMBER, SpellType.MELEE, EmberSpells::melee);
        SpellRegistry.register(Spell.EMBER, SpellType.RANGE, EmberSpells::range);
        SpellRegistry.register(Spell.EMBER, SpellType.SELF, EmberSpells::self);
    }

    private static boolean melee(CastContext ctx){
        LivingEntity target = getTargetInRange(ctx.caster, 4);
        if (target == null) return false;

        SpellScheduler.start(ctx, ctx.isLong? 80: 40, 5,
                c->{
                    Vec3 pos = target.position().add(new Vec3(0, 10, 0));

                    float scale = Mth.lerp(target.getRandom().nextFloat(), 2, 6) ;
                    sendParticleCylinder(c.level, pos, 0.5f, 3, 80, false,
                            List.of(ParticleTypes.FLAME, ParticleTypes.SMOKE,
                                    new DustParticleOptions(0xff7f00, scale),
                                    new DustParticleOptions(0xffd400, scale)
                            ));
                    if (c.age % 15 == 0){
                        spawnFireBall(ctx, pos, new Vec3(0, -1, 0), 2);
                    }
                }, _ ->{});

        return true;
    }
    private static boolean range(CastContext ctx){
        SpellScheduler.start(ctx, ctx.isLong? 60: 30, 10,
                c-> spawnFireBall(c, c.caster.getEyePosition(), ctx.caster.getHeadLookAngle(), c.isStrong? 1.6f: 1), _ ->{});

        return true;
    }
    private static boolean self(CastContext ctx){
        if (ctx.caster.getAttached(ModAttachments.DOME) != null) return false;
        int duration = ctx.isLong? 160: 100;
        ctx.caster.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, duration));

        DomeData data = new DomeData(1, 0xff7b00, ctx.spell, ctx.level.getGameTime(), duration, 0.1f, 0.05f);
        ctx.caster.setAttached(ModAttachments.DOME, data);

        SpellScheduler.start(ctx, duration, 1,
                c -> {
                    float radius = data.radius() * (1 + c.age * 0.025f);
                    float damage = (float) c.age / ctx.totalTicks * (c.isStrong ? 20 : 12);
                    Vec3 center = c.caster.getBoundingBox().getCenter();

                    Consumer<LivingEntity> hit = (e) -> {
                        e.hurtServer(c.level, c.level.damageSources().playerAttack(c.caster), damage);
                        Vec3 pos = e.getBoundingBox().getCenter();
                        e.igniteForTicks(1);
                        c.level.sendParticles(ParticleTypes.LAVA, pos.x, pos.y, pos.z, 5, 0.5, 0.5, 0.5, 0.05);
                    };

                    if (c.isSplash) {
                        forEachEntityInRadius(c.level, c.caster, center, radius, hit);
                    } else {
                        LivingEntity e = getNearestEntity(c.level, c.caster, center, radius);
                        if (e != null) hit.accept(e);
                    }

                    if (c.age % 3 == 0) c.level.playSound(null, center.x, center.y, center.z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.4f, c.progress() * 0.5f + 0.5f);
                    if (c.age % 5 == 0) c.level.playSound(null, center.x, center.y, center.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.3f, c.progress() * 0.5f + 0.5f);
                    if (c.age % 4 == 0) c.level.playSound(null, center.x, center.y, center.z, SoundEvents.FIRE_AMBIENT, SoundSource.PLAYERS, 1f, c.progress() * 0.5f + 0.5f);

                }, c->{
                    Vec3 center = c.caster.getBoundingBox().getCenter();
                    float radius = data.radius() * (1 + c.age * 0.025f);

                    forEachEntityInRadius(c.level, c.caster, center, radius, e -> {
                        e.hurtServer(c.level, c.level.damageSources().explosion(null, c.caster), c.isStrong? 40: 25);
                        e.igniteForSeconds(3);
                    });

                    c.caster.removeAttached(DOME);
                    playSound(c.level, center, SoundEvents.GENERIC_EXPLODE.value(), 1, 1.5f, 0.4f, 0.8f);
                    List<ParticleOptions> particles = List.of(
                            ParticleTypes.FLAME
                    );
                    addParticleSphere(c.level, center, radius, 20, Vec3.ZERO, particles);
                    c.level.sendParticles(ColorParticleOption.create(ParticleTypes.FLASH, ARGB.multiplyAlpha(data.color(), 0.7f)), true, false, center.x, center.y, center.z, (int) (radius * 3), radius, radius, radius, 0);
                });
        return true;
    }

    public static void spawnFireBall(CastContext ctx, Vec3 pos, Vec3 dir, float speed){
        SpellProjectileEntity fireball = new SpellProjectileEntity(ModEntities.SPELL_PROJECTILE, ctx.level);
        fireball.init(ctx, Spell.EMBER, false, projectile -> //onTick
            {
                sendRandomParticle(ctx.level, projectile.position(), 0.3, 1, 0.3, 20,
                        List.of(
                                ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER,
                                new DustParticleOptions(0xff7f00, 1.4f)
                        ));
                sendRandomParticle(ctx.level, projectile.position(), 0.3, 1, 0.3, 10,
                        List.of(
                                ParticleTypes.SMOKE
                        ));
            }, (hitResult, projectile) -> {
                Vec3 hitPos = hitResult.getLocation();
                List<Entity> entities = new ArrayList<>();

                if (ctx.isSplash) {
                    forEachEntityInRadius(ctx.level, null, hitPos, 3, entities::add);
                } else {
                    entities.add(getNearestEntity(ctx.level, null, hitPos, 1f));
                }

                for (Entity entity : entities){
                    if (entity == null) continue;
                    entity.push(entity.position().subtract(hitPos).normalize().scale(projectile.getDeltaMovement().length()));
                    if (entity instanceof ServerPlayer p) p.connection.send(new ClientboundSetEntityMotionPacket(p));
                    if (entity == ctx.caster) continue;
                    entity.igniteForSeconds(2);
                    entity.hurtServer(ctx.level, ctx.level.damageSources().explosion(entity, ctx.caster), ctx.isStrong? 30f: 20f);
                }

                playSound(ctx.level, hitPos, SoundEvents.DRAGON_FIREBALL_EXPLODE, 2f, 2f, 0.7f, 1.5f);

                forEachBlockInRadius(ctx.level, BlockPos.containing(hitPos), 2, 4, (blockPos, state)->{
                   List<Block> blocks = List.of(Blocks.LAVA, Blocks.MAGMA_BLOCK, Blocks.MAGMA_BLOCK, Blocks.FIRE, Blocks.NETHERRACK);

                   if (state == Blocks.AIR.defaultBlockState() || state.getBlock().getExplosionResistance() > 1000 || state.canBeReplaced() ||
                           ctx.level.getBlockState(blockPos.above()).getBlock() != Blocks.AIR || blocks.contains(state.getBlock())) return;

                   ctx.level.setBlockAndUpdate(blockPos, blocks.get(ctx.level.getRandom().nextInt(blocks.size())).defaultBlockState());
                });
            }
        );

        fireball.setPos(pos);
        fireball.shoot(dir.x, dir.y, dir.z, speed, 0);
        playSound(ctx.level, pos, SoundEvents.ENDER_DRAGON_SHOOT, 1f, 1f, 0.7f, 1.5f);
        ctx.level.addFreshEntity(fireball);
    }
}
