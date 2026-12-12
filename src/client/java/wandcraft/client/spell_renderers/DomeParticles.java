package wandcraft.client.spell_renderers;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import wandcraft.casting.data.DomeData;
import wandcraft.mod_registerers.ModAttachments;
import wandcraft.spells.Spell;

import java.util.List;

import static wandcraft.casting.CastUtils.addParticleSphere;

public class DomeParticles {
    public static void initialize(){
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            ClientLevel level = mc.level;
            if (level == null || mc.isPaused()) return;

            for (AbstractClientPlayer player: level.players()){
                DomeData data = player.getAttached(ModAttachments.DOME);
                if (data == null || data.spell() != Spell.EMBER) continue;

                float age = level.getGameTime() - data.startTick();
                float radius = data.radius() * (1 + age * 0.025f);

                Vec3 center = player.getBoundingBox().getCenter();

                int count = Math.max(2, (int) (radius * radius * radius * 0.2));

                List<ParticleOptions> particles = List.of(
//                        new DustParticleOptions(ARGB.opaque(data.color()), level.getRandom().nextFloat() * 0.4f + 1f),
//                        ParticleTypes.FLAME
                        ParticleTypes.DRIPPING_LAVA
                        );
                Vec3 speed = player.getDeltaMovement();
                addParticleSphere(level, center, radius, count, speed, particles);
            }
        });
    }
}
