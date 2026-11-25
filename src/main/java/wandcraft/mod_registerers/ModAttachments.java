package wandcraft.mod_registerers;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import wandcraft.Wandcraft;

public class ModAttachments {
    public static final float MAX_ENERGY = 100f;

    public static final AttachmentType<Float> ENERGY = AttachmentRegistry.create(
            Wandcraft.id("example_string_attachment"),
            builder -> builder
                    .initializer(()->MAX_ENERGY)
                    .persistent(Codec.FLOAT)
                    .syncWith(ByteBufCodecs.FLOAT, AttachmentSyncPredicate.targetOnly())
                    .copyOnDeath()
    );

    public static float getEnergy(Player player){
        return player.getAttachedOrCreate(ENERGY);
    }

    public static boolean spendEnergy(ServerPlayer player, float cost){
        float e = getEnergy(player);
        if (e < cost) return false;
        player.setAttached(ModAttachments.ENERGY, e - cost);
        return true;
    }

    public static void initialize(){}

}
