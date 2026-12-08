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
import wandcraft.spells.Spell;
import wandcraft.spells.SpellType;

import static wandcraft.casting.CastUtils.getTargetInRange;
import static wandcraft.casting.CastUtils.playSound;
import static wandcraft.casting.SpellScheduler.endCast;

public class LevitationSpells {

    public static void register(){
        SpellRegistry.register(Spell.LEVITATION, SpellType.MELEE, LevitationSpells::melee);
        SpellRegistry.register(Spell.LEVITATION, SpellType.RANGE, LevitationSpells::range);
        SpellRegistry.register(Spell.LEVITATION, SpellType.SELF, LevitationSpells::self);
    }

    private static boolean melee(CastContext ctx){
        LivingEntity target = getTargetInRange(ctx.caster, 4);
        if (target == null) return false;

        SpellScheduler.start(ctx, ctx.isLong? 140: 80, 1,
            c->{
                double dist = c.caster.position().distanceTo(target.position());
                if (dist > 12) endCast(c);

                Vec3 eyePos = c.caster.getEyePosition();
                Vec3 targetPos = eyePos.add(c.caster.getHeadLookAngle().scale(c.isStrong? 8: 4));
                Vec3 offset = targetPos.subtract(target.position());

                if (offset.length() > 2) offset = offset.normalize().scale(2f);
                target.setDeltaMovement(offset);
                if (target instanceof ServerPlayer player) player.connection.send(new ClientboundSetEntityMotionPacket(player));
                target.resetFallDistance();
                target.setNoGravity(true);

                Vec3 ray = target.getBoundingBox().getCenter().subtract(eyePos);
                double spacing = 0.4;
                int points = (int) (ray.length() / spacing);

                if (ctx.age % 4 == 0) c.level.playSound(null, eyePos.x, eyePos.y, eyePos.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1, c.progress() * 0.8f + 0.8f);

                for (int i = 4; i <= points; i++) {
                    Vec3 pos = eyePos.add(ray.normalize().scale(spacing).scale(i));
                    c.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 1, 0.1, 0.1, 0.1, 0);
                }
            },
            c->{
                target.setNoGravity(false);
                Vec3 pos = target.position();
                c.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y, pos.z, 20, 0.3, 0.3, 0.3, 0.01);
            }
        );
        return true;
    }
    private static boolean range(CastContext ctx){
        return true;
    }
    private static boolean self(CastContext ctx){
        return true;
    }
}
