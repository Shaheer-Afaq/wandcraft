package wandcraft.casting.spells;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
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

import static wandcraft.casting.CastUtils.*;

public class FireSpells {

    public static void register(){
        SpellRegistry.register(Spell.FIRE, SpellType.MELEE, FireSpells::melee);
        SpellRegistry.register(Spell.FIRE, SpellType.RANGE, FireSpells::range);
        SpellRegistry.register(Spell.FIRE, SpellType.SELF, FireSpells::self);
    }

    private static boolean melee(CastContext ctx){
        LivingEntity target = getTargetInRange(ctx.caster, 4);
        if (target == null) return false;

        SpellScheduler.start(ctx, ctx.isLong? 80: 40, 5,
                (c, age)->{
                    Vec3 pos = target.position().add(new Vec3(0, 10, 0));

                    float scale = Mth.lerp(target.getRandom().nextFloat(), 2, 6) ;
                    summonParticleCylinder(c.level, pos, 0.5f, 3, 80, false,
                            List.of(ParticleTypes.FLAME, ParticleTypes.SMOKE,
                                    new DustParticleOptions(0xff7f00, scale),
                                    new DustParticleOptions(0xffd400, scale)
                            ));
                    if (age % 15 == 0){
                        spawnFireBall(ctx, pos, new Vec3(0, -1, 0), 2);
                    }
                }, c->{});

        return true;
    }
    private static boolean range(CastContext ctx){
        SpellScheduler.start(ctx, ctx.isLong? 60: 30, 10,
                (c, age)->{
                    spawnFireBall(c, c.caster.getEyePosition(), ctx.caster.getHeadLookAngle(), c.isStrong? 1.6f: 1);
                }, c->{});

        return true;
    }
    private static boolean self(CastContext ctx){
        if (ctx.caster.getAttached(ModAttachments.DOME) != null) return false;
        int duration = ctx.isLong? 120: 60;
        ctx.caster.setAttached(ModAttachments.DOME, new DomeData(2, 0x99ea8d02));
        ctx.caster.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, duration));
        SpellScheduler.start(ctx, duration, 1,
                (c, age) -> {
                }, c->{
                    c.caster.setAttached(ModAttachments.DOME, null);
                });
        return true;
    }

    public static void spawnFireBall(CastContext ctx, Vec3 pos, Vec3 dir, float speed){
        SpellProjectileEntity fireball = new SpellProjectileEntity(ModEntities.SPELL_PROJECTILE, ctx.level);
        fireball.init(ctx, Spell.FIRE, 1f, (hitResult, projectile) -> //onHit
            {
                Vec3 hitPos = hitResult.getLocation();
                List<Entity> entities = new ArrayList<>();

                if (ctx.isSplash) {
                    entities = ctx.level.getEntities(ctx.caster, getHitboxAround(hitPos, 3f));
                } else if (hitResult instanceof EntityHitResult entityHitResult){
                    entities.add(entityHitResult.getEntity());
                }

                for (Entity entity : entities){
                    entity.igniteForSeconds(2);
                    entity.hurtServer(ctx.level, ctx.level.damageSources().explosion(entity, ctx.caster), ctx.isStrong? 10f: 6f);
                    entity.push(entity.position().subtract(hitPos).normalize().scale(projectile.getDeltaMovement().length() * 0.2));
                }

                playSound(ctx.level, hitPos, SoundEvents.DRAGON_FIREBALL_EXPLODE, 2f, 2f, 0.7f, 1.5f);

                forEachBlockInRadius(ctx.level, BlockPos.containing(hitPos), 2, 4, (blockPos, state)->{
                   List<Block> blocks = List.of(Blocks.LAVA, Blocks.MAGMA_BLOCK, Blocks.MAGMA_BLOCK, Blocks.FIRE, Blocks.NETHERRACK);

                   if (state == Blocks.AIR.defaultBlockState() || state.getBlock().getExplosionResistance() > 1000 || state.canBeReplaced() ||
                           ctx.level.getBlockState(blockPos.above()).getBlock() != Blocks.AIR || blocks.contains(state.getBlock())) return;

                   ctx.level.setBlockAndUpdate(blockPos, blocks.get(ctx.level.getRandom().nextInt(blocks.size())).defaultBlockState());
                });
            },
                projectile -> //onTick
            {
                sendRandomParticle(ctx.level, projectile.position(), 0.3, 1, 0.3, 20,
                        List.of(
                                ParticleTypes.FLAME,
                                new DustParticleOptions(0xff7f00, 1.4f)
                        ));
                sendRandomParticle(ctx.level, projectile.position(), 0.3, 1, 0.3, 10,
                        List.of(
                                ParticleTypes.SMOKE
                        ));
            }
        );

        fireball.setPos(pos);
        fireball.shoot(dir.x, dir.y, dir.z, speed, 0);
        playSound(ctx.level, pos, SoundEvents.ENDER_DRAGON_SHOOT, 1f, 1f, 0.7f, 1.5f);
        ctx.level.addFreshEntity(fireball);
    }
}
