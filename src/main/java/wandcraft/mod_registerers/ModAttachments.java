package wandcraft.mod_registerers;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import wandcraft.Wandcraft;
import wandcraft.casting.data.DomeData;

public class ModAttachments {
    public static final float MAX_ENERGY = 100f;
    public static final int MAX_COOLDOWN = 60;

    public static final AttachmentType<Float> ENERGY = AttachmentRegistry.create(
            Wandcraft.id("energy"),
            builder -> builder
                    .initializer(()->MAX_ENERGY)
                    .persistent(Codec.FLOAT)
                    .syncWith(ByteBufCodecs.FLOAT, AttachmentSyncPredicate.targetOnly())
                    .copyOnDeath()
    );

    public static final AttachmentType<Long> COOLDOWN = AttachmentRegistry.create(
            Wandcraft.id("cooldown"),
            builder -> builder
                    .initializer(()-> 0L)
                    .persistent(Codec.LONG)
                    .syncWith(ByteBufCodecs.LONG, AttachmentSyncPredicate.targetOnly())
                    .copyOnDeath()
    );

    public static final AttachmentType<DomeData> DOME = AttachmentRegistry.create(
            Wandcraft.id("dome"),
            builder -> builder
                    .syncWith(DomeData.STREAM_CODEC, AttachmentSyncPredicate.all())
    );

    public static final AttachmentType<Boolean> REWIND = AttachmentRegistry.create(
            Wandcraft.id("rewind"),
            builder -> builder
                    .syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all())
    );

    public static void spendEnergy(Player player, float cost){
        float e = player.getAttachedOrCreate(ENERGY);
        player.setAttached(ENERGY, e - cost);
    }

    public static float getEnergy(Player player){
        return player.getAttachedOrCreate(ENERGY);
    }

    public static long getCooldown(Player player){
        return player.getAttachedOrCreate(COOLDOWN);
    }
    public static void resetCooldown(ServerPlayer player){
        player.setAttached(COOLDOWN, player.level().getGameTime() + MAX_COOLDOWN);
    }
    public static void initialize(){}

}
