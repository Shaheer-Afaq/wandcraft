package wandcraft.mod_registerers;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import wandcraft.Wandcraft;

public class ModAttachments {
    public static final float MAX_ENERGY = 100f;
    public static final int MAX_COOLDOWN = 60;

    public static final AttachmentType<Float> ENERGY = AttachmentRegistry.create(
            Wandcraft.id("example_string_attachment"),
            builder -> builder
                    .initializer(()->MAX_ENERGY)
                    .persistent(Codec.FLOAT)
                    .syncWith(ByteBufCodecs.FLOAT, AttachmentSyncPredicate.targetOnly())
                    .copyOnDeath()
    );

    public static void initialize(){}

}
