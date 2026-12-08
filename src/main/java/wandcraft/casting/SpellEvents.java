package wandcraft.casting;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import wandcraft.casting.data.DomeData;
import wandcraft.spells.Spell;
import wandcraft.spells.SpellType;
import wandcraft.utils.TaskScheduler;


import static wandcraft.casting.CastUtils.forEachEntityInRadius;
import static wandcraft.casting.CastUtils.sendRandomParticle;
import static wandcraft.casting.SpellScheduler.endCast;
import static wandcraft.mod_registerers.ModAttachments.DOME;

public class SpellEvents {
    public static void initialize(){

    }
}
