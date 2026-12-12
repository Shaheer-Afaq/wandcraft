package wandcraft.casting.spells;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import wandcraft.casting.CastContext;
import wandcraft.casting.SpellRegistry;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellType;

import static wandcraft.casting.CastUtils.*;
import static wandcraft.casting.spells.RewindTracker.getSnapshot;
import static wandcraft.casting.spells.RewindTracker.rewind;

public class RewindSpells {
    public static void register(){
        SpellRegistry.register(Spell.REWIND, SpellType.MELEE, RewindSpells::melee);
        SpellRegistry.register(Spell.REWIND, SpellType.RANGE, RewindSpells::range);
        SpellRegistry.register(Spell.REWIND, SpellType.SELF, RewindSpells::self);
    }

    private static boolean melee(CastContext ctx){
        LivingEntity target = getTargetInRange(ctx.caster, 4);
        if (target == null) return false;
        int ticksAgo = ctx.isLong? 140: 70;

        if (ctx.isSplash) groupRewind(ctx, target, 4, ticksAgo);
        rewind(target, ticksAgo);

        ctx.level.playSound(null, target.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1, 1);

        return true;
    }

    private static boolean range(CastContext ctx) {

        return true;
    }
    private static boolean self(CastContext ctx) {
        int ticksAgo = ctx.isLong? 140: 70;
        if (getSnapshot(ctx.caster, ticksAgo) == null) return false;

        if (ctx.isSplash) groupRewind(ctx, ctx.caster, 4, ticksAgo);
        rewind(ctx.caster, ticksAgo);
        ctx.level.playSound(null, ctx.caster.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1, 1);

        return true;
    }

    private static void groupRewind(CastContext ctx, LivingEntity center, float radius, int ticksAgo){
        Vec3 c = center.getBoundingBox().getCenter();
        forEachEntityInRadius(ctx.level, center, c, radius, e-> {if (e != ctx.caster) rewind(e, ticksAgo);});
        sendParticleRing(ctx.level, c, radius, 50, 0.0, ParticleTypes.TRIAL_SPAWNER_DETECTED_PLAYER);
        sendParticleRing(ctx.level, c, radius, 50, 0.02, ParticleTypes.WITCH);
    }

}
