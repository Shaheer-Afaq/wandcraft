package wandcraft.casting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.core.jmx.Server;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.logging.Level;

public class CastUtils {
    public static LivingEntity getTargetInRange(LivingEntity looker, int range){
        Vec3 lookDir = looker.getHeadLookAngle();
        Vec3 start = looker.getEyePosition();
        Vec3 end = start.add(lookDir.scale(range));
        AABB searchBox = new AABB(start, end).inflate(1);

        EntityHitResult hit = ProjectileUtil.getEntityHitResult(
                looker, start, end, searchBox,
                e -> !e.isSpectator() && e.isPickable() && e instanceof LivingEntity,
                range * range
        );
        return hit != null && hit.getEntity() instanceof LivingEntity target? target : null;
    }

    public static void summonParticleCylinder(ServerLevel level, Vec3 pos, float height, float radius, int count, boolean hollow, List<ParticleOptions> particles){
        RandomSource random = level.getRandom();

        for (int i = 0; i < count; i++){
            double angle = random.nextDouble() * Math.PI * 2;
            double r = (hollow? 1 : Math.sqrt(random.nextDouble())) * radius;
            double x = pos.x + Math.cos(angle) * r;
            double y = pos.y + random.nextDouble() * height;
            double z = pos.z + Math.sin(angle) * r;

            ParticleOptions particle = particles.get(random.nextInt(particles.size()));
            level.sendParticles(particle, x, y, z, 1, 0, 0, 0, 0);
        }
    }

    public static void sendRandomParticle(ServerLevel level, Vec3 pos, double xd, double yd, double zd, int count, List<ParticleOptions> particles){
        ParticleOptions particle = particles.get(level.getRandom().nextInt(particles.size()));
        level.sendParticles(particle, pos.x, pos.y, pos.z, count, xd, yd, zd, 0);
    }

    public static void playSound(ServerLevel level, Vec3 pos, SoundEvent sound, float minVol, float maxVol, float minPitch, float maxPitch){
        RandomSource random = level.getRandom();
        level.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.PLAYERS, Mth.lerp(random.nextFloat(), minVol, maxVol), Mth.lerp(random.nextFloat(), minPitch, maxPitch));
    }

    public static void forEachBlockInRadius(ServerLevel level, BlockPos center, int radius, int height, BiConsumer<BlockPos, BlockState> consumer){
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-radius, height == 0? -radius: -height, -radius),
                center.offset(radius, height == 0? radius: height, radius)
        )){
            int dx = pos.getX() - center.getX();
            int dz = pos.getZ() - center.getZ();
            if (dx*dx + dz*dz > radius*radius) continue;

            consumer.accept(pos, level.getBlockState(pos));
        }
    }

    public static AABB getHitboxAround(Vec3 pos, float radius) {
        return new AABB(pos.x - radius, pos.y - radius, pos.z - radius,
                        pos.x + radius, pos.y + radius, pos.z + radius);
    }
}
