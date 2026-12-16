package wandcraft.casting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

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

    public static void sendParticleCylinder(ServerLevel level, Vec3 pos, float height, float radius, int count, boolean hollow, List<ParticleOptions> particles){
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

    public static void addParticleSphere(Level level, Vec3 center, float radius, int count, Vec3 speed, List<ParticleOptions> particles){
        RandomSource random = level.getRandom();

        for (int  i = 0; i < count; i++) {
            double theta = random.nextDouble() * Math.PI * 2;
            double y = random.nextDouble() * 2 - 1 ;
            double r = Math.sqrt(1 - y * y);
            double x =  Math.cos(theta) * r;
            double z = Math.sin(theta) * r;

            double dist = Math.cbrt((float) random.nextDouble()) * radius;
            double X = center.x + x * dist;
            double Y = center.y + y * dist;
            double Z = center.z + z * dist;

            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(particles.get(random.nextInt(particles.size())), true, false, X, Y, Z, 0, x, y, z, 0.1);
            } else {
                level.addParticle(particles.get(random.nextInt(particles.size())), X, Y, Z, speed.x, speed.y, speed.z);
            }
        }
    }

    public static void sendParticleRing(ServerLevel level, Vec3 center, float radius, int count, double speed, ParticleOptions particle) {
        for (double  i = 0; i < 2 * Math.PI; i += 2 * Math.PI / count) {
            double dx = Math.sin(i);
            double dz = Math.cos(i);
            double x = center.x + dx * radius;
            double z = center.z + dz * radius;
            level.sendParticles(particle, true, false, x, center.y, z, 0, dx, 0, dz, speed);
        }
    }

    public static void sendRandomParticle(ServerLevel level, Vec3 pos, double xd, double yd, double zd, int count, List<ParticleOptions> particles){
        ParticleOptions particle = particles.get(level.getRandom().nextInt(particles.size()));
        level.sendParticles(particle, pos.x, pos.y, pos.z, count, xd, yd, zd, 0);
    }

    public static void sendParticleBurst(ServerLevel level, Vec3 pos, int count, List<ParticleOptions> particles) {
        RandomSource random = level.getRandom();

        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2;
            double dy = random.nextDouble() * 2 - 1;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);

            ParticleOptions particle = particles.get(random.nextInt(particles.size()));

            level.sendParticles(particle, true, false, pos.x, pos.y, pos.z, 0, dx, dy, dz, 0.1 + random.nextDouble() * 0.3);
        }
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
        return new AABB(pos, pos).inflate(radius);
    }

    public static void forEachEntityInRadius(ServerLevel level, LivingEntity except, Vec3 center, float radius, Consumer<LivingEntity> consumer) {
        float radiusSqr = radius * radius;
        for (LivingEntity entity: level.getEntitiesOfClass(LivingEntity.class, getHitboxAround(center, radius))){
            if (entity == except || entity.isSpectator() || !entity.isAlive()) continue;
            if (entity.getBoundingBox().distanceToSqr(center) > radiusSqr) continue;
            consumer.accept(entity);
        }
    }

    public static LivingEntity getNearestEntity(ServerLevel level, LivingEntity except, Vec3 center, float radius){
        LivingEntity nearest = null;
        double radiusSqr = radius * radius;
        double nearestDistSqr = radiusSqr;

        for (LivingEntity entity: level.getEntitiesOfClass(LivingEntity.class, getHitboxAround(center, radius))){
            if (entity == except || entity.isSpectator() || !entity.isAlive()) continue;

            double distSqr = entity.getBoundingBox().distanceToSqr(center);
            if (distSqr < nearestDistSqr) {
                nearest = entity;
                nearestDistSqr = distSqr;
            }
        }
        return nearest;
    }

    public static void sendParticleRay(ServerLevel level, Vec3 from, Vec3 to, float spacing, int count, ParticleOptions particle){
        Vec3 ray = to.subtract(from);
        int points = (int) (ray.length() / spacing);

        for (int i = 2; i <= points; i++) {
            Vec3 pos = from.add(ray.normalize().scale(spacing).scale(i));
            level.sendParticles(particle, true, false, pos.x, pos.y, pos.z, count, 0.1, 0.1, 0.1, 0);
        }
    }

    public static boolean isPresent(LivingEntity entity, Level level){
        return entity.isAlive() && entity.level() == level;
    }

    public static Vec3 directionAroundPerpendicular(Vec3 perpDir, double angleRadians) {
        Vec3 k = perpDir.normalize();
        Vec3 helper = Math.abs(k.x) < 0.9 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
        Vec3 v0 = k.cross(helper).normalize();

        double cos = Math.cos(angleRadians);
        double sin = Math.sin(angleRadians);

        return v0.scale(cos).add(k.cross(v0).scale(sin)).normalize();
    }
}
